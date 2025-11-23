package com.arinax.services.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arinax.entities.ChooseWinner;
import com.arinax.entities.FullMap;
import com.arinax.entities.Post;
import com.arinax.entities.Room;
import com.arinax.entities.User;
import com.arinax.entities.UserTransaction;
import com.arinax.exceptions.ApiException;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.ChooseWinnerDto;
import com.arinax.playloads.NotificationDto;
import com.arinax.repositories.ChooseWinnerRepo;
import com.arinax.repositories.FullMapRepo;
import com.arinax.repositories.PostRepo;
import com.arinax.repositories.RoomRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.repositories.UserTransactionRepo;
import com.arinax.services.ChooseWinnerService;
import com.arinax.services.NotificationService;

import jakarta.transaction.Transactional;
@Service
public class ChooseWinnerServiceImpl implements ChooseWinnerService{

	@Autowired
	ModelMapper modelMapper;
	@Autowired
	ChooseWinnerRepo chooseWinnerRepo;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    FullMapRepo fullMapRepo;
    @Autowired
    PostRepo postRepo;
    @Autowired
    UserRepo userRepo;
    @Autowired
    UserTransactionRepo userTransactionRepo;
    @Autowired
    RoomRepo roomRepo;
	@Override
	public List<ChooseWinnerDto> chooseWinnersForFullMap(Integer fullMapId, List<User> users) {
	    List<ChooseWinnerDto> dtos = new ArrayList<>();

	    for (User user : users) {
	        ChooseWinner cw = new ChooseWinner();
	        cw.setParentType("FULLMAP");
	        cw.setParentId(fullMapId);
	        cw.setUser(user);

	        ChooseWinner saved = chooseWinnerRepo.save(cw);
	        dtos.add(modelMapper.map(saved, ChooseWinnerDto.class));
	    }

	    return dtos;
	}

	
	@Override
	public List<ChooseWinnerDto> chooseWinnersForTournament(Integer postId, List<User> users) {
		 List<ChooseWinnerDto> dtos = new ArrayList<>();
		for (User user : users) {
            ChooseWinner cw = new ChooseWinner();
            cw.setParentType("TOURNAMENT");
            cw.setParentId(postId);
            cw.setUser(user);
            ChooseWinner saved = chooseWinnerRepo.save(cw);
            dtos.add(modelMapper.map(saved, ChooseWinnerDto.class));
        }
		 return dtos;
    }
		
	@Transactional
	@Override
	public List<ChooseWinnerDto> chooseWinnersForRoom(Integer roomId, List<User> users, Double position, String message) {
	    List<ChooseWinnerDto> dtos = new ArrayList<>();

	    Room room = roomRepo.findById(roomId)
	            .orElseThrow(() -> new ResourceNotFoundException("Room", "roomId", roomId));
	    
	    room.setStatus(Room.RoomStatus.ALL_DONE);
	    room = roomRepo.saveAndFlush(room);
	   // roomRepo.save(room);
	    Double entryFee = room.getEntryFee() != null ? room.getEntryFee() : 0.0;

	    for (User user : users) {
	        // create winner record
	        ChooseWinner cw = new ChooseWinner();
	        cw.setParentType("ROOM");
	        cw.setParentId(roomId);
	        cw.setUser(user);
	        cw.setMessage(message);
	        cw.setPosition(position);

	        ChooseWinner saved = chooseWinnerRepo.save(cw);

	        // process reward logic (reuseable method)
	        String title="Room";
	        processWinnerReward(saved, entryFee,title);

	        dtos.add(modelMapper.map(saved, ChooseWinnerDto.class));
	    }

	    return dtos;
	}

	/**
	 * Reuseable reward logic (balance update, transaction, notification)
	 */
	private void processWinnerReward(ChooseWinner saved, Double entryFee,String title) {
	    // multiplier
	    double multiplier = saved.getPosition() != null ? saved.getPosition() : 1.0;
	    double creditedAmount = entryFee * multiplier;

	    // update balance
	    User winnerUser = saved.getUser();
	    double currentBalance = winnerUser.getBalance() != null ? winnerUser.getBalance() : 0.0;
	    winnerUser.setBalance(currentBalance + creditedAmount);
	    userRepo.save(winnerUser);

	    // transaction
	    UserTransaction txn = new UserTransaction();
	    txn.setUser(winnerUser);
	    txn.setAmount(creditedAmount);
	    txn.setType("CREDITED");
	    txn.setReason("Match");
	    txn.setTitle(title);
	    txn.setDateTime(LocalDateTime.now());
	    userTransactionRepo.save(txn);

	    // notification
	    NotificationDto winNotification = new NotificationDto();
	    winNotification.setMessage(saved.getMessage());

	    Map<String, String> metadata = new HashMap<>();
	    metadata.put("winnerId", String.valueOf(saved.getChooseWinnerId()));
	    metadata.put("msg", saved.getMessage());

	    notificationService.createNotification(winNotification, winnerUser.getId(), metadata);
	}


	@Override
	public ChooseWinnerDto updateWinnerDetails(Integer winnerId, Double position, String message) {
	    ChooseWinner cw = chooseWinnerRepo.findById(winnerId)
	            .orElseThrow(() -> new ApiException("Winner not found"));

	    // update basic fields
	    cw.setPosition(position);
	    cw.setMessage(message);

	    // save winner first
	    ChooseWinner saved = chooseWinnerRepo.save(cw);

	    // --- Calculate credit ---
	    double multiplier = saved.getPosition() != null ? saved.getPosition() : 1.0;
	    double entryFee = 0.0;

	    if ("FULLMAP".equalsIgnoreCase(cw.getParentType())) {
	        FullMap map = fullMapRepo.findById(cw.getParentId())
	                .orElseThrow(() -> new ResourceNotFoundException("FullMap", "id", cw.getParentId()));
	        entryFee = map.getEntryFee() != null ? map.getEntryFee() : 0.0;
	    } else if ("TOURNAMENT".equalsIgnoreCase(cw.getParentType())) {
	        Post post = postRepo.findById(cw.getParentId())
	                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", cw.getParentId()));
	        entryFee = post.getEntryFee() != null ? post.getEntryFee() : 0.0;
	    }

	    double creditedAmount = entryFee * multiplier;

	    // --- Update user balance ---
	    User winnerUser = cw.getUser();
	    double currentBalance = winnerUser.getBalance() != null ? winnerUser.getBalance() : 0.0;
	    winnerUser.setBalance(currentBalance + creditedAmount);
	    userRepo.save(winnerUser);

	    // --- Save transaction ---
	    UserTransaction txn = new UserTransaction();
	    txn.setUser(winnerUser);
	    txn.setAmount(creditedAmount);
	    txn.setType("CREDITED");
	    txn.setTitle(cw.getParentType());
	    txn.setReason(saved.getMessage());
	    txn.setDateTime(LocalDateTime.now());
	    userTransactionRepo.save(txn);

	    // --- Send notification ---
	    NotificationDto winNotification = new NotificationDto();
	    winNotification.setMessage(saved.getMessage());

	    Map<String, String> metadata = new HashMap<>();
	    metadata.put("winnerId", String.valueOf(saved.getChooseWinnerId()));
	    metadata.put("msg", saved.getMessage());

	    notificationService.createNotification(winNotification, winnerUser.getId(), metadata);

	    return modelMapper.map(saved, ChooseWinnerDto.class);
	}


	@Override
	public List<ChooseWinnerDto> getWinnersByFullMapId(Integer fullMapId) {
	    List<ChooseWinner> winners = chooseWinnerRepo.findByParentTypeAndParentId("FULLMAP", fullMapId);

	    return winners.stream()
	            .map(cw -> modelMapper.map(cw, ChooseWinnerDto.class))
	            .toList();
	}
	@Override
	public List<ChooseWinnerDto> getWinnersByPostId(Integer postId) {
	    List<ChooseWinner> winners = chooseWinnerRepo.findByParentTypeAndParentId("TOURNAMENT", postId);

	    return winners.stream()
	            .map(cw -> modelMapper.map(cw, ChooseWinnerDto.class))
	            .toList();
	}


	@Override
	public List<ChooseWinnerDto> getWinnersByRoomId(Integer roomId) {
		 List<ChooseWinner> winners = chooseWinnerRepo.findByParentTypeAndParentId("ROOM", roomId);

		    return winners.stream()
		            .map(cw -> modelMapper.map(cw, ChooseWinnerDto.class))
		            .toList();
	}
}
