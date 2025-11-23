package com.arinax.services;

import java.util.List;

import com.arinax.playloads.MapDto;

public interface MapService {

	MapDto createMap(MapDto mapDto);

	MapDto updateMap(MapDto mapDto, Integer mapId);

	void deleteMap(Integer mapId);

	MapDto getMap(Integer mapId);

	List<MapDto> getMaps();

}