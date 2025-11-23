package com.arinax.playloads;

import java.time.LocalDateTime;

import com.arinax.entities.Map;
import com.arinax.entities.FullMap.FullMapStatus;

import lombok.Data;
@Data
public class FullMapDto {

	private Integer  fullmapId;

	private String title;
	
	//@Column(length = 1000)
	private String winnerRewards; // JSON or comma separated, e.g. "5:1.8,10:1.2"

	private String content;

	private String imageName1;
	private String imageName2;


	private LocalDateTime addedDate;

	private int totalParticipant;
	private LocalDateTime startTime;
	
	private Double entryFee;
	
	
	    private FullMapStatus status;
	    
//	    public enum FullMapStatus {
//	        PRIVATE, REJECTED, PENDING,COIN_TIME,ALL_DONE
//	    }
//	
	    private int duration;    
	    private int pricePool;
		private int maxplayer;
		private String roomId;
		private String roomPw;
	    private GameDto game;

	    private GameModeDto gameMode;
	 
	    private UserDto user;
	    private MapDto map;
}
