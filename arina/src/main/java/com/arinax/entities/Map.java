package com.arinax.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="map")
@NoArgsConstructor
@Data
public class Map {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer mapId;
	
	@Column(name="mapTitle",length = 100,nullable = false)
	private String mapTitle;
	
//	@Column(name="description")
//	private String gameDescription;
	

}
