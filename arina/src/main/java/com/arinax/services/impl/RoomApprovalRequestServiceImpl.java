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

import com.arinax.entities.Room;
import com.arinax.entities.RoomApprovalRequest;
import com.arinax.entities.RoomApprovalRequest.ApprovedStatus;
import com.arinax.entities.User;
import com.arinax.entities.UserTransaction;
import com.arinax.exceptions.ApiException;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.NotificationDto;
import com.arinax.playloads.RoomApprovalRequestDto;
import com.arinax.repositories.RoomApprovalRequestRepo;
import com.arinax.repositories.RoomRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.repositories.UserTransactionRepo;
import com.arinax.services.NotificationService;
import com.arinax.services.RoomApprovalRequestService;



@Service
public class RoomApprovalRequestServiceImpl implements RoomApprovalRequestService{

	@Autowired
	RoomRepo roomRepo;
	
	@Autowired
	UserRepo userRepo;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	RoomApprovalRequestRepo roomApprovalRequestRepo;
	
	@Autowired
	UserTransactionRepo userTransactionRepo;
	 @Autowired
	 private RoomApprovalRequestRepo roomApprovalRepo;
	
	 @Autowired
	    NotificationService notificationService;
	@Override
	public RoomApprovalRequestDto createRoomApproval(RoomApprovalRequestDto roomApprovalRequestDto, Integer roomId, Integer userId) {
	    Room room = roomRepo.findById(roomId)
	            .orElseThrow(() -> new ResourceNotFoundException("Room", "Room ID", roomId));

	    User user = userRepo.findById(userId)
	            .orElseThrow(() -> new ResourceNotFoundException("User", "User ID", userId));

	    // duplicate check
	    Optional<RoomApprovalRequest> existing = roomApprovalRequestRepo.findByRoomAndUser(room, user);
	    if (existing.isPresent()) {
	        throw new ApiException("You already requested for this Room");
	    }

	    // increase participant count
	    room.setTotalParticipant(room.getTotalParticipant() + 1);
	    
	    if (user.getBalance() < room.getEntryFee()) {
	        throw new ApiException("Insufficient Balance");
	    }

	    if (room.getStatus() == Room.RoomStatus.DISAPPEAR ||
	        room.getStatus() == Room.RoomStatus.PRIVATE) {
	        throw new ApiException("This Room has already been Approved/Rejected.");
	    }

	    RoomApprovalRequest ab = new RoomApprovalRequest();
	    ab.setStatus(RoomApprovalRequest.ApprovedStatus.PENDING);
	    ab.setUser(user);
	    ab.setRoom(room);
	    ab.setRequestAt(LocalDateTime.now());

	   // room.setStatus(Room.RoomStatus.PLAYER_APPROVED);// creator le accept garya paxi matra garne

	    RoomApprovalRequest saved = roomApprovalRequestRepo.save(ab);
	    Map<String, String> roomAppReq = new HashMap<>();
	    roomAppReq.put("roomAppId", String.valueOf(saved.getRoomAppId()));
	    roomAppReq.put("roomID",String.valueOf(saved.getRoom().getRoomId())); 
	   
	    NotificationDto notificationDto = new NotificationDto();
        notificationDto.setMessage("New Player Avilable For Your Room.");
       
        notificationService.createNotification(notificationDto, room.getUser().getId(),roomAppReq);
	    return modelMapper.map(saved, RoomApprovalRequestDto.class);
	}

	
	@Override
	public RoomApprovalRequestDto approveRoomRequest(Integer roomAppId, Integer userId) {
	    RoomApprovalRequest roomapp = roomApprovalRepo.findById(roomAppId)
	            .orElseThrow(() -> new ResourceNotFoundException("RoomApprovalRequest", "RoomApp ID", roomAppId));

	    if (roomapp.getRoom().getGameID() == null || roomapp.getRoom().getGameID().trim().isEmpty() ||
	        roomapp.getRoom().getGamePw() == null || roomapp.getRoom().getGamePw().trim().isEmpty()) {
	        throw new ApiException("Room's Id and Password are required before approving players for the room");
	    }

	    User currentuser = userRepo.findById(userId)
	            .orElseThrow(() -> new ResourceNotFoundException("User", "User ID", userId));

	    if (roomapp.getRoom().getUser().getId() != currentuser.getId()) {
	        throw new ApiException("You are not authorized to approve this request");
	    }


	    if (roomapp.getStatus() != RoomApprovalRequest.ApprovedStatus.PENDING) {
	        throw new ApiException("Request has already been approved or rejected");
	    }

	    if (roomapp.getUser().getBalance() < roomapp.getRoom().getEntryFee()) {
	        throw new ApiException("Insufficient balance");
	    }

	    // Room status update
	    roomapp.getRoom().setStatus(Room.RoomStatus.PRIVATE);
	    roomRepo.save(roomapp.getRoom());

	    // Deduct balance and update R flag
	    User user = roomapp.getUser();
	    user.setBalance(user.getBalance() - roomapp.getRoom().getEntryFee());
	    
	    userRepo.save(user);

	    // Transaction record
	    UserTransaction txn = new UserTransaction();
	    txn.setUser(user);
	    txn.setAmount(-roomapp.getRoom().getEntryFee());
	    txn.setType("DEBITED");
	    txn.setReason("MATCH");
	    txn.setTitle("ROOM");
	    txn.setDateTime(LocalDateTime.now());
	    userTransactionRepo.save(txn);

	    // Update approval status
	    roomapp.setStatus(RoomApprovalRequest.ApprovedStatus.CREATOR_APPROVED);
	    RoomApprovalRequest updatedRequest = roomApprovalRepo.save(roomapp);

	    // Reject all other pending requests
	    List<RoomApprovalRequest> pendingRequests = roomApprovalRepo.findByRoomAndStatus(
	            roomapp.getRoom(), RoomApprovalRequest.ApprovedStatus.PENDING
	    );
	    for (RoomApprovalRequest req : pendingRequests) {
	        if (!req.getRoomAppId().equals(updatedRequest.getRoomAppId())) {
	            req.setStatus(RoomApprovalRequest.ApprovedStatus.REJECTED);
	            roomApprovalRepo.save(req);

	            Map<String, String> reject = new HashMap<>();
	            reject.put("roomAppId", String.valueOf(req.getRoomAppId()));
	            reject.put("Status", req.getStatus().name());

	            NotificationDto rejectNotification = new NotificationDto();
	            rejectNotification.setMessage("Your request for the room has been rejected");
	            notificationService.createNotification(rejectNotification, req.getUser().getId(), reject);
	        }
	    }

	    // Notify approved user
	    Map<String, String> approved = new HashMap<>();
	    approved.put("roomAppId", String.valueOf(updatedRequest.getRoomAppId()));
	    approved.put("roomID", String.valueOf(updatedRequest.getRoom().getRoomId()));
	    approved.put("Status", updatedRequest.getStatus().name());

	    NotificationDto notificationDto = new NotificationDto();
	    notificationDto.setMessage("You are approved! Pickup your GameId and Password");
	    notificationService.createNotification(notificationDto, updatedRequest.getUser().getId(), approved);

	    return modelMapper.map(updatedRequest, RoomApprovalRequestDto.class);
	}


	@Override
	public List<RoomApprovalRequestDto> getAllApprovalsByRoomId(Integer roomId, ApprovedStatus status) {
	    Room room = roomRepo.findById(roomId)
	            .orElseThrow(() -> new ResourceNotFoundException("Room", "Room ID", roomId));

	    List<RoomApprovalRequest> approvals;
	    
	    if (status != null) {
	        approvals = roomApprovalRepo.findByRoomAndStatus(room, status);
	        		
	    } else {
	        approvals = roomApprovalRepo.findByRoom(room);
	    }
	    
	    return approvals.stream()
	            .map(request -> modelMapper.map(request, RoomApprovalRequestDto.class))
	            .collect(Collectors.toList());
	}







	
}
