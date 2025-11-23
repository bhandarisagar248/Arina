package com.arinax.playloads;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ReportDto {
	
	    private Integer reportId;
	  
	  private String parentType;  // e.g. "TOURNAMENT", "FULLMAP", "LEAGUE","ROOM"
	    private Integer parentId;


	    private UserDto user;
	    private LocalDateTime createdAt;
	    private String message;
	    private String status; 
}
