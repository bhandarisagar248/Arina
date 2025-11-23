package com.arinax.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.arinax.entities.Map;
import com.arinax.entities.Map;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.MapDto;
import com.arinax.playloads.MapDto;
import com.arinax.repositories.MapRepo;
import com.arinax.repositories.MapRepo;
import com.arinax.services.MapService;

@Service
public class MapServiceImpl implements MapService{

	@Autowired
	private MapRepo mapRepo;

	@Autowired
	private ModelMapper modelMapper;

	@Override
	public MapDto createMap(MapDto mapDto) {
		Map cat = this.modelMapper.map(mapDto, Map.class);
		Map addedCat = this.mapRepo.save(cat);
		return this.modelMapper.map(addedCat, MapDto.class);
	}

	
	
	
	
	
	@Override
	public MapDto updateMap(MapDto mapDto, Integer mapId) {
	    Map map = this.mapRepo.findById(mapId)
	            .orElseThrow(() -> new ResourceNotFoundException("Map", "Map Id", mapId));

	    if (StringUtils.hasText(mapDto.getMapTitle())) {
	        map.setMapTitle(mapDto.getMapTitle());
	    }


	    Map updatedMap = this.mapRepo.save(map);
	    return this.modelMapper.map(updatedMap, MapDto.class);
	}


	
	//Delete Map
	@Override
	public void deleteMap(Integer mapId) {

		Map cat = this.mapRepo.findById(mapId)
				.orElseThrow(() -> new ResourceNotFoundException("Map ", "map id", mapId));
		this.mapRepo.delete(cat);
	}

	
	//GetCAtegory BY Id
	@Override
	public MapDto getMap(Integer mapId) {
		Map cat = this.mapRepo.findById(mapId)
				.orElseThrow(() -> new ResourceNotFoundException("Map", "map id", mapId));

		return this.modelMapper.map(cat, MapDto.class);
	}

	//GetAll CAtegory
	@Override
	public List<MapDto> getMaps() {

		List<Map> maps = this.mapRepo.findAll();
		List<MapDto> catDtos = maps.stream().map((cat) -> this.modelMapper.map(cat, MapDto.class))
				.collect(Collectors.toList());

		return catDtos;
	}

}
