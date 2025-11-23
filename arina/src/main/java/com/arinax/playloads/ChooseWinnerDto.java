package com.arinax.playloads;

import lombok.Data;

@Data
public class ChooseWinnerDto {

	    private Integer WinnerId;
	  
	  private String parentType;  // e.g. "TOURNAMENT", "FULLMAP", "LEAGUE"
	    private Integer parentId;

	    private UserDto user;

	    private String message;
	    private Double position;
}
