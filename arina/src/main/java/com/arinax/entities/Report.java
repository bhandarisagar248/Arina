package com.arinax.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity
public class Report {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer reportId;
	  
	  private String parentType;  // e.g. "TOURNAMENT", "FULLMAP", "LEAGUE","ROOM"
	    private Integer parentId;

	    @ManyToOne
	    private User user;

	    private String message;
	     
	    private LocalDateTime createdAt;
	    @Enumerated(EnumType.STRING)
	    private ReportStatus status = ReportStatus.PENDING;  // default pending
	    
	    public enum ReportStatus {
	        PENDING, APPROVED, REJECTED, REFUNDED
	    }
}
