package com.arinax.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.entities.User;
import com.arinax.playloads.ChooseWinnerDto;
import com.arinax.playloads.WinnerRequest;
import com.arinax.playloads.WinnerUpdateRequest;
import com.arinax.repositories.UserRepo;
import com.arinax.services.ChooseWinnerService;

@RestController
@RequestMapping("/api/v1")
public class ChooseWinnerController {
	@Autowired
	private  ChooseWinnerService winnerService;
	
	@Autowired
	UserRepo userRepo;
	
	@PostMapping("/fullmap/{fullMapId}/winners")
	public List<ChooseWinnerDto> chooseWinnersForFullMap(
	        @PathVariable Integer fullMapId,
	        @RequestBody List<Integer> userIds) {

	    List<User> users = userRepo.findAllById(userIds);
	    return winnerService.chooseWinnersForFullMap(fullMapId, users);
	}
	
	
	@PostMapping("/turnment/{postId}/winners")
	 public List<ChooseWinnerDto>  chooseWinnersForTurnment(
	            @PathVariable Integer postId,
	            @RequestBody List<Integer> userIds) {

	        List<User> users = userRepo.findAllById(userIds);
	        return  winnerService.chooseWinnersForTournament(postId, users);
	      
	    }
	@PostMapping("/room/{roomId}/winners")
	public List<ChooseWinnerDto> chooseWinnersForRoom(
	        @PathVariable Integer roomId,
	        @RequestBody WinnerRequest request) {

	    List<User> users = userRepo.findAllById(request.getUserIds());

	    return winnerService.chooseWinnersForRoom(
	            roomId,
	            users,
	            request.getPosition(),
	            request.getMessage()
	    );
	}

	@PutMapping("/winners/{winnerId}")
    public ResponseEntity<ChooseWinnerDto> updateWinnerDetails(
            @PathVariable Integer winnerId,
            @RequestBody WinnerUpdateRequest request) {

        ChooseWinnerDto updated = winnerService.updateWinnerDetails(
                winnerId,
                request.getPosition(),
                request.getMessage()
        );

        return ResponseEntity.ok(updated);
    }
	@GetMapping("/fullmap/{fullMapId}/winners")
	public ResponseEntity<List<ChooseWinnerDto>> getWinnersByFullMapId(@PathVariable Integer fullMapId) {
	    List<ChooseWinnerDto> winners = winnerService.getWinnersByFullMapId(fullMapId);
	    return ResponseEntity.ok(winners);
	}
	
	@GetMapping("/tournament/{postId}/winners")
	public ResponseEntity<List<ChooseWinnerDto>> getWinnersByPostId(@PathVariable Integer postId) {
	    List<ChooseWinnerDto> winners = winnerService.getWinnersByPostId(postId);
	    return ResponseEntity.ok(winners);
	}
	@GetMapping("/room/{roomId}/winners")
	public ResponseEntity<List<ChooseWinnerDto>> getWinnersByRoomId(@PathVariable Integer roomId) {
	    List<ChooseWinnerDto> winners = winnerService.getWinnersByRoomId(roomId);
	    return ResponseEntity.ok(winners);
	}
}
