package com.arinax.services.impl;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.arinax.entities.Game;
import com.arinax.entities.Topup;
import com.arinax.entities.Topup.TopupStatus;
import com.arinax.entities.User;
import com.arinax.entities.UserTransaction;
import com.arinax.exceptions.ApiException;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.NotificationDto;
import com.arinax.playloads.TopupDto;
import com.arinax.repositories.GameRepo;
import com.arinax.repositories.TopupRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.repositories.UserTransactionRepo;
import com.arinax.services.NotificationService;
import com.arinax.services.TopupService;
@Service
public class TopupServiceImpl implements TopupService{

	@Autowired
	UserRepo userRepo;
	@Autowired
	GameRepo gameRepo;
	@Autowired
	TopupRepo topupRepo;
	@Autowired
	ModelMapper modelMapper;
	@Autowired
	UserTransactionRepo userTransactionRepo;
	@Autowired
	NotificationService notificationService;
	
	
	@Override
	public TopupDto createTopUp(TopupDto topupDto, Integer gameId, Principal principal) {

	    User user = this.userRepo.findByEmail(principal.getName())
	            .orElseThrow(() -> new ResourceNotFoundException(User.class, "email", principal.getName()));

	    //Remaning verify admin 
//	    User admin = this.userRepo.findByEmail(principal.getName())
//	            .orElseThrow(() -> new ResourceNotFoundException(User.class, "email", principal.getName()));
//
//	   if( admin.getRoles().contains("ROLE_ADMIN")!
	    
	    Game game = this.gameRepo.findById(gameId)
	            .orElseThrow(() -> new ResourceNotFoundException("Game", "game id", gameId));

	    // ==== Validation and balance handling ====
	    boolean coinProvided = topupDto.getCoin() != null && topupDto.getCoin() > 0;
	    boolean amountProvided = topupDto.getAmount() != null && topupDto.getAmount() > 0;

	    if (!coinProvided && !amountProvided) {
	        throw new ApiException("Either coin or amount must be provided.");
	    }

	    if (coinProvided) {
	        if (user.getBalance() < topupDto.getCoin()) {
	            throw new ApiException("Insufficient coin balance for top-up.");
	        }
	        // Deduct balance
	        user.setBalance(user.getBalance() - topupDto.getCoin());
	        userRepo.save(user);
	    }
	    Topup topup = this.modelMapper.map(topupDto, Topup.class);
	    if(amountProvided) {
	    topup.setAmount(topupDto.getAmount());	
	    }
	    // (amountProvided case → no balance check)

	    // ==== Save Topup ====
	   
	    topup.setUser(user);
	    topup.setGame(game);
	    topup.setGameID(topupDto.getGameID());
	    topup.setStatus(Topup.TopupStatus.PENDING);

	    Topup newtopup = this.topupRepo.save(topup);

	    // ==== Notify Admins ====
	    List<User> admins = userRepo.findAllByRoleName("ADMIN");
	    if (!admins.isEmpty()) {
	        List<Integer> adminIds = admins.stream().map(User::getId).toList();

	        String msg = "New TopUp request from user: " + user.getEmail()
	                   + " for game: " + game.getGameTitle();

	        Map<String, String> data = new HashMap<>();
	        data.put("topupId", newtopup.getTopupId().toString());
	        data.put("status", newtopup.getStatus().name());

	        notificationService.sendNotificationToUsers(adminIds, msg, data);
	    }

	    return this.modelMapper.map(newtopup, TopupDto.class);
	}

	
	@Override
	public List<TopupDto> getAllTopupsByStatus(Topup.TopupStatus status) {

		List<Topup> topups = this.topupRepo.findByStatus(status);
		List<TopupDto> userDtos = topups.stream().map(topup -> this.topupToDto(topup)).collect(Collectors.toList());

		return userDtos;
	}
	
	@Override
	public TopupDto rejectTopup(Integer topupId,Principal principal) {
		Topup topup = this.topupRepo.findById(topupId)
				.orElseThrow(() -> new ResourceNotFoundException("Topup", "topupId", topupId));

		if (topup.getStatus() != TopupStatus.PENDING) {
		    throw new ApiException("Topup should be in pending status.");
		}
//velidation this method should run only by admin
	    User admin = this.userRepo.findByEmail(principal.getName())
	            .orElseThrow(() -> new ResourceNotFoundException(User.class, "email", principal.getName()));

	    topup.setStatus(Topup.TopupStatus.REJECTED);
	    topupRepo.save(topup);
	    
	  		Map<String, String> data = new HashMap<>();
	  		data.put("topupId", String.valueOf(topup.getTopupId()));
	  		data.put("status", String.valueOf(topup.getStatus().name()));
	  		NotificationDto notificationDto = new NotificationDto();
	  		String msg = "Your TopUp Request is Reject ";
	  		notificationDto.setMessage(msg);
	  		notificationService.createNotification(notificationDto,topup.getUser().getId(), data);

	  return modelMapper.map(topup, TopupDto.class);
		
	}
	
	
	@Override
	public TopupDto approvedTopup(Integer topupId, Principal principal ) {
		
		Topup topup = this.topupRepo.findById(topupId)
				.orElseThrow(() -> new ResourceNotFoundException("Topup", "topupId", topupId));
		
		
		User user=topup.getUser();
		
		if(user.getBalance()<topup.getCoin()) {
			throw new ApiException("Insufficent coin of user");
		}
		if(topup.getCoin() !=null) {
			user.setBalance(topup.getUser().getBalance()-topup.getCoin());
			userRepo.save(user);
			 UserTransaction txn = new UserTransaction();
		        txn.setUser(user);
		        txn.setAmount(-topup.getCoin()); // negative means debit
		        txn.setType("DEBITED");
		        txn.setReason("coin is Detected From Your account");
		        txn.setDateTime(LocalDateTime.now());
		        //-----------------------------------------------------
		        userTransactionRepo.save(txn); // Save transaction
		}
		topup.setStatus(Topup.TopupStatus.Approved);
		topupRepo.save(topup);
	    
	     
		Map<String, String> data = new HashMap<>();
		data.put("topupId", String.valueOf(topup.getTopupId()));
		data.put("status", String.valueOf(topup.getStatus().name()));
		NotificationDto notificationDto = new NotificationDto();
		String msg = "Your TopUp Request is Approved ";
		notificationDto.setMessage(msg);
		notificationService.createNotification(notificationDto,topup.getUser().getId(), data);

return modelMapper.map(topup, TopupDto.class);
		
	}

	
	@Override
	public List<TopupDto> getAllTopupsByStatusAndUser(Topup.TopupStatus status, Integer userId) {

	    List<Topup> topups = this.topupRepo.findByStatusAndUser_Id(status, userId);

	    return topups.stream()
	                 .map(this::topupToDto)
	                 .collect(Collectors.toList());
	}

	public Topup dtoToTopup(TopupDto topupDto) {
		Topup topup = this.modelMapper.map(topupDto, Topup.class);
		return topup;
	}

	public TopupDto topupToDto(Topup topup) {
		TopupDto topupDto = this.modelMapper.map(topup, TopupDto.class);
		return topupDto;
	}
	
}
