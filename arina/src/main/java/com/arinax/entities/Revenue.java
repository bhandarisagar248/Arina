package com.arinax.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Revenue {
 

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long revenueId;

    private Double actualRevenue;       // कति आय भयो
  
 boolean d=false;
 boolean w=false;
    
    private LocalDateTime date;  // आय भएको मिति/समय
    
    public Revenue(Double actualRevenue, LocalDateTime date) {
        this.actualRevenue = actualRevenue;
        this.date = date;
    }

}
