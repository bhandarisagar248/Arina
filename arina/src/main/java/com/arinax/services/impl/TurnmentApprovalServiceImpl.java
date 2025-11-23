package com.arinax.services.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arinax.entities.FullMapApproval;
import com.arinax.entities.Post;
import com.arinax.entities.RoomApprovalRequest;
import com.arinax.entities.TurnmentApproval;
import com.arinax.entities.User;
import com.arinax.entities.UserTransaction;
import com.arinax.exceptions.ApiException;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.FullMapApprovalDto;
import com.arinax.playloads.NotificationDto;
import com.arinax.playloads.TurnmentApprovalDto;
import com.arinax.playloads.UserDto;
import com.arinax.repositories.PostRepo;

import com.arinax.repositories.TurnmentApprovalRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.repositories.UserTransactionRepo;
import com.arinax.services.NotificationService;
import com.arinax.services.TurnmentApprovalService;


@Service
public class TurnmentApprovalServiceImpl implements TurnmentApprovalService{

	@Autowired
	PostRepo postRepo;
	
	@Autowired
	UserRepo userRepo;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	NotificationService notificationService;
	@Autowired
	UserTransactionRepo userTransactionRepo;
	 @Autowired
	 private TurnmentApprovalRepo turnmentApprovalRepo;
	 
	@Override
	public TurnmentApprovalDto createTurnmentApproval(TurnmentApprovalDto turnmentApprovalDto, Integer postId,
			Integer userId) {
		 Post post = postRepo.findById(postId)
		            .orElseThrow(() -> new ResourceNotFoundException("Post", "Post ID", postId));

		
		    User user = userRepo.findById(userId)
		            .orElseThrow(() -> new ResourceNotFoundException("User", "User ID", userId));
		    
		    user.setT(true);
		    // check duplicate
		    Optional<TurnmentApproval> existing = turnmentApprovalRepo.findByPost_PostIdAndUser_Id(postId, userId);
		    if (existing.isPresent()) {
		        throw new ApiException("You already requested for this post");
		    }
		    post.setTotalParticipant(post.getTotalParticipant()+1);
		    if (user.getBalance() < post.getEntryFee()) {
		        throw new ApiException("Insufficient Coin");
		    }

		    if (post.getStatus() == Post.PostStatus.REJECTED ||//reject=game dismiss=rollback the coin
		        post.getStatus() == Post.PostStatus.PRIVATE) {//private=game started
		        throw new ApiException("This Room has already been Approved/Rejected.");
		    }
		    
		    
		    TurnmentApproval  tuap=new TurnmentApproval();
		    tuap.setPost(post);
		    tuap.setUser(user);
		    tuap.setStatus(TurnmentApproval.ApprovedStatus.PENDING);
		    tuap.setRequestAt(LocalDateTime.now());
		    userRepo.save(user);
		    TurnmentApproval saved = this.turnmentApprovalRepo.save(tuap);
		    
		    Map<String, String> turnmentAppReq = new HashMap<>();
		    turnmentAppReq.put("turnmentAppId*", String.valueOf(saved.getPostAppId()));
		    turnmentAppReq.put("turnmentID",String.valueOf(saved.getPost().getPostId())); 
		   turnmentAppReq.put("Status", saved.getStatus().name()) ;
		   
		    NotificationDto notificationDto = new NotificationDto();
	        notificationDto.setMessage("New Player Avilable For Your Turnment.");
	       
	        notificationService.createNotification(notificationDto, post.getUser().getId(),turnmentAppReq);
		    return this.modelMapper.map(saved, TurnmentApprovalDto.class);
	}

	//get all pending approval by postID
	@Override
	public List<TurnmentApprovalDto> getAllApprovalsByPostId(Integer postId) {
		
		 List<TurnmentApproval> pendingApprovals =
				 turnmentApprovalRepo.findByPost_PostIdAndStatusOrderByRequestAtAsc(postId, TurnmentApproval.ApprovedStatus.PENDING);
		
		    return pendingApprovals.stream()
		        .map(approval -> modelMapper.map(approval, TurnmentApprovalDto.class))
		        .collect(Collectors.toList());
		}
	
	@Override
	public List<TurnmentApprovalDto> getApprovalsByPostIdAndStatus(Integer postId, TurnmentApproval.ApprovedStatus status) {
	    return turnmentApprovalRepo
	            .findByPost_PostIdAndStatusOrderByRequestAtAsc(postId, status)
	            .stream()
	            .map(approval -> modelMapper.map(approval, TurnmentApprovalDto.class))
	            .collect(Collectors.toList());
	}


	//
	@Override
	public TurnmentApprovalDto approvePostRequest(Integer postAppId) {
	    TurnmentApproval turnmentApproval = turnmentApprovalRepo.findById(postAppId)
	            .orElseThrow(() -> new ResourceNotFoundException("TurnmentApproval", "TurnmentApproval ID", postAppId));

	    if (turnmentApproval.getPost().getGamePw() == null || turnmentApproval.getPost().getGamePw().trim().isEmpty() ||
	    	    turnmentApproval.getPost().getGameID() == null || turnmentApproval.getPost().getGameID().trim().isEmpty()) {
	    	    throw new ApiException("Please Enter GameID and Pw Before Approving players for the tournament!");
	    	}

	    User player = turnmentApproval.getUser();
	    double totalblc = player.getBalance();
	    double entryfee = turnmentApproval.getPost().getEntryFee();

	    if (totalblc < entryfee) {
	        throw new ApiException("Insufficient Coin of player");
	        //1. reject or delete the approval
	    }

	    // Deduct balance
	    player.setBalance(totalblc - entryfee);

	    // Save transaction
	    UserTransaction txn = new UserTransaction();
	    txn.setUser(player);
	    txn.setAmount(-entryfee); // negative = debit
	    txn.setType("DEBITED");
	    txn.setReason("MATCH");
	    txn.setTitle(turnmentApproval.getPost().getGame().getGameTitle());
	    txn.setDateTime(LocalDateTime.now());
	    userTransactionRepo.save(txn);
	    
	 
	    // Update and save approval status
	    turnmentApproval.setStatus(TurnmentApproval.ApprovedStatus.CREATOR_APPROVED); // Assuming you have a field `approved` or similar
	    turnmentApprovalRepo.save(turnmentApproval);
	    
	    Map<String, String> turnmentAppReq = new HashMap<>();
	    turnmentAppReq.put("turnmentAppId*", String.valueOf(turnmentApproval.getPostAppId()));
	    turnmentAppReq.put("turnmentID",String.valueOf(turnmentApproval.getPost().getPostId())); 
	   turnmentAppReq.put("Status", turnmentApproval.getStatus().name()) ;
	   
	    NotificationDto notificationDto = new NotificationDto();
        notificationDto.setMessage("You are Selected for the Turnement copy the Id and Passwrod.");
       
        notificationService.createNotification(notificationDto, turnmentApproval.getUser().getId(),turnmentAppReq);
	    // Convert to DTO and return
	    return modelMapper.map(turnmentApproval, TurnmentApprovalDto.class);
	}


	@Override
	public TurnmentApprovalDto getTurnmentApprovalById(Integer postAppId) {
	    TurnmentApproval turnmentApproval = this.turnmentApprovalRepo.findById(postAppId)
	            .orElseThrow(() -> new ResourceNotFoundException("TurnmentApproval", "postAppId", postAppId));

	    TurnmentApprovalDto dto = this.turnmentApprovalToDto(turnmentApproval);

	    // Ensure gameID/gamePw set in DTO
	    if (dto.getPost() != null && turnmentApproval.getPost() != null) {
	        dto.getPost().setGameID(turnmentApproval.getPost().getGameID());
	        dto.getPost().setGamePw(turnmentApproval.getPost().getGamePw());
	    }

	    return dto;
	}


	public TurnmentApproval dtoToTurnmentApproval(TurnmentApprovalDto turnmentApprovalDto) {
	    return this.modelMapper.map(turnmentApprovalDto, TurnmentApproval.class);
	}

	public TurnmentApprovalDto turnmentApprovalToDto(TurnmentApproval turnmentApproval) {
	    return this.modelMapper.map(turnmentApproval, TurnmentApprovalDto.class);
	}

//	public UserDto userToDto(User user) {
//		UserDto userDto = this.modelMapper.map(user, UserDto.class);
//		return userDto;
//	}
}
