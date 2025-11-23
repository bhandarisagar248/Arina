package com.arinax.entities;

import java.time.LocalDateTime;
import java.util.Set;

import com.arinax.entities.Room.RoomStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "videos")
@NoArgsConstructor
@Data
public class Video {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int videoId;
	
	@Column(name = "videolink", nullable = false)
	private String videoLink;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;
	
	private LocalDateTime createdAt;
	
	private LocalDateTime startAt;
	
    @Enumerated(EnumType.STRING)
    private VideoStatus status;
    
    public enum VideoStatus {
        UPCOMMING,PUBLISHED
    }
}
