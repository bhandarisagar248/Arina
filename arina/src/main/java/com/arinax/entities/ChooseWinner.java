package com.arinax.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.ManyToOne;

import lombok.Data;
@Data
@Entity
public class ChooseWinner {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer chooseWinnerId;
	  
	  private String parentType;  // e.g. "TOURNAMENT", "FULLMAP", "LEAGUE"
	    private Integer parentId;

	    @ManyToOne
	    private User user;

	    private String message;
	    private Double position;

}
