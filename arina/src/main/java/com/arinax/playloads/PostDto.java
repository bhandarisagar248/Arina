package com.arinax.playloads;

import java.time.LocalDateTime;
import java.util.Date;

import com.arinax.entities.Map;
import com.arinax.entities.Post.PostStatus;

import jakarta.persistence.Column;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class PostDto {

	private Integer postId;
	
	private String title;
	
	private String content;
	
	private LocalDateTime addedDate;

	 private String gameID;
	    private String gamePw;
	
	private LocalDateTime startTime;
	private Double winingPrices;
	private GameDto game;

	private UserDto user;

	private GameModeDto gameMode;
	
	private Double entryFee;
	
	 private String imageName1;
	 private String imageName2;
	 
	 private PostStatus status;

	 private Integer perKill;
	
	 private MapDto map;
	
	 private int totalParticipant;
	
	
}
