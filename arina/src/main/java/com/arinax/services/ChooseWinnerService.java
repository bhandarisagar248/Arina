package com.arinax.services;

import java.util.List;

import com.arinax.entities.User;
import com.arinax.playloads.ChooseWinnerDto;

public interface ChooseWinnerService {

	 public List<ChooseWinnerDto> chooseWinnersForFullMap(Integer fullMapId, List<User> users);
	 
	 public List<ChooseWinnerDto>  chooseWinnersForTournament(Integer postId, List<User> users);
	 
	// public List<ChooseWinnerDto>  updateWinnerDetails(Integer winnerId, int position, String message);
	 public ChooseWinnerDto updateWinnerDetails(Integer winnerId, Double position, String message);

	List<ChooseWinnerDto> getWinnersByFullMapId(Integer fullMapId);

	List<ChooseWinnerDto> getWinnersByPostId(Integer postId);

	List<ChooseWinnerDto> chooseWinnersForRoom(Integer roomId, List<User> users, Double position, String message);

	public List<ChooseWinnerDto> getWinnersByRoomId(Integer roomId);
	

	
}
