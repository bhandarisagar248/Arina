package com.arinax.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Entity
public class Topup {
	 @Id
	  @GeneratedValue(strategy = GenerationType.IDENTITY)
	Integer topupId;
	
	private String gameID;
	
	private Double coin;
	
	private String customMsg;
	
	private String itemName;
	
	private Double amount;
	 @ManyToOne
	    private User user;
	 
	 @ManyToOne
		@JoinColumn(name = "game_id")
		private Game game;
	 
	 @Enumerated(EnumType.STRING)
	    private TopupStatus status;
	    
	    public enum TopupStatus {
	       Approved, PENDING,REJECTED
	    }
	
	 
}
