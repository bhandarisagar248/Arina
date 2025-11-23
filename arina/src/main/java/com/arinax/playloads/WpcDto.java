package com.arinax.playloads;

import lombok.Data;

@Data
public class WpcDto {

	private int wpcId;

	    private UserDto user;
	 
	 private String subscriptionToken;
}
