package com.arinax.playloads;

import java.time.LocalDateTime;


import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class VideoDto {
	private int videoId;
	
	private String videoLink;
	
	
    private GameDto game;
	
	private LocalDateTime createdAt;
	
    private VideoStatus status;
    private LocalDateTime startAt;
    
    public enum VideoStatus {
        UPCOMMING,PUBLISHED
    }
}
