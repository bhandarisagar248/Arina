package com.arinax.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
//web push certificate
@Data
@Entity
@Table(
	    name = "wpc",
	    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "subscription_token"})
	)
public class Wpc {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int wpcId;

	
	 @ManyToOne
	    private User user;
	 
	 private String subscriptionToken;
}
