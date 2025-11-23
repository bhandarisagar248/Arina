package com.arinax.playloads;

import java.time.LocalDateTime;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
public class RevenueDto {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long revenueId;

	    private Double actualRevenue;       // कति आय भयो
	  
	 boolean d=false;
	 boolean w=false;
	    
	    private LocalDateTime date;  // आय भएको मिति/सम
}
