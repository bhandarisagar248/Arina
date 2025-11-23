package com.arinax.entities;

import java.time.LocalDateTime;
import java.util.HashMap;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyJoinColumn;
import lombok.Data;
@Entity
@Data
public class FullMap {


	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer  fullMapId;

	@Column(name = "fullmap_title", length = 100, nullable = false)
	private String title;

	@Column(length = 1000000000)
	private String content;

	@Column(length = 1000)
	private String winnerRewards; // JSON or comma separated, e.g. "5:1.8,10:1.2"
	
	private String imageName1;
	private String imageName2;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime addedDate;

	@Column(name = "event_start", nullable = true)
	private LocalDateTime startTime;
	
	private Double entryFee;
	
	private int totalParticipant;
	private int duration;
	private int pricePool;
	private int maxplayer;
	
	private String roomId;
	private String roomPw;
	
	 @Enumerated(EnumType.STRING)
	 @Column(name = "status") 
	    private FullMapStatus status;
	    
	    public enum FullMapStatus {
	        PRIVATE, REJECTED, PENDING,COIN_TIME,ALL_DONE
	    }
	
	    @ManyToOne
	    @JoinColumn(name = "game_id")
	    private Game game;

	    @ManyToOne
	    @JoinColumn(name = "mode_id", nullable = false)
	    private GameMode gameMode;
	    
	    @ManyToOne
	    @JoinColumn(name = "map_id")
	    private Map map;
	 
	@ManyToOne
	private User user;
	

}
