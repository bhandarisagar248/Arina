package com.arinax.playloads;

import com.arinax.entities.Topup.TopupStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class TopupDto {
	
	Integer topupId;
	
	private String gameID;//uid
	
	private Double coin;
	private Double amount;
	
	private String customMsg;
	
	private String itemName;//
	
	private UserDto user;

	private GameDto game;//pubg,freefire,bgmi
	 
	
	private TopupStatus status;
	    
//	    public enum TopupStatus {
//	       Approved, PENDING,REJECTED
//	    }
	
	 
}
