package com.arinax.services;

import java.util.List;

import com.arinax.playloads.VideoDto;
import com.arinax.playloads.WpcDto;

public interface WpcService {

	// create
		WpcDto createWpc(WpcDto videoDto, Integer userId);

		List<WpcDto> getAllForUser(Integer userId);
}
