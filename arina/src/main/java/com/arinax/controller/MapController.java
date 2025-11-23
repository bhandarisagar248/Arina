package com.arinax.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.playloads.ApiResponse;
import com.arinax.playloads.MapDto;
import com.arinax.services.MapService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/maps")
public class MapController {
	@Autowired
	private MapService mapService;

	// create

	@PostMapping("/")
	public ResponseEntity<MapDto> createCategory(@Valid @RequestBody MapDto mapDto) {
		MapDto createMap = this.mapService.createMap(mapDto);
		return new ResponseEntity<MapDto>(createMap, HttpStatus.CREATED);
	}

	// update

	@PutMapping("/{gaId}")
	public ResponseEntity<MapDto> updateMap(@Valid @RequestBody MapDto mapDto,
	        @PathVariable("gaId") Integer gaId) {
	    MapDto updatedMap = this.mapService.updateMap(mapDto, gaId);
	    return new ResponseEntity<>(updatedMap, HttpStatus.OK);
	}


	// delete

	@DeleteMapping("/{gaId}")
	public ResponseEntity<ApiResponse> deleteMap(@PathVariable Integer gaId) {
		this.mapService.deleteMap(gaId);
		return new ResponseEntity<ApiResponse>(new ApiResponse("Map is deleted successfully !!", true),
				HttpStatus.OK);
	}
	// get

	@GetMapping("/{gaId}")
	public ResponseEntity<MapDto> getMap(@PathVariable Integer gaId) {

		MapDto mapDto = this.mapService.getMap(gaId);

		return new ResponseEntity<MapDto>(mapDto, HttpStatus.OK);

	}

	// get all
	@GetMapping("/")
	public ResponseEntity<List<MapDto>> getMaps() {
		List<MapDto> maps = this.mapService.getMaps();
		return ResponseEntity.ok(maps);
	}

}
