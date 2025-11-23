package com.arinax.services;

import java.util.List;

import com.arinax.entities.Video;
import com.arinax.entities.Video.VideoStatus;
import com.arinax.playloads.VideoDto;
import com.arinax.playloads.VideoResponse;

public  interface VideoService {


	// create
	VideoDto createVideo(VideoDto videoDto, Integer gameId);

	// update
			VideoDto updateVideo(VideoDto videoDto, Integer videoId);

			// delete
			void deleteVideo(Integer videoId);

			// get

			VideoDto getVideoById(Integer videoId);

			// get All

			VideoResponse getAllVideos(Integer pageNumber, Integer pageSize, String sortBy, String sortDir);


			List<VideoDto> getVideosByGame(Integer gameId);


			//List<VideoDto> getVideosByUser(Integer userId);

			//List<VideoDto> searchVideos(Double keyword);

			//List<VideoDto> searchVideos(Double entryFee, String gameType);

			List<VideoDto> getVideosByStatus(Video.VideoStatus status);

			List<VideoDto> getVideosByStatusAndGame(VideoStatus status, Integer gameId);

			
}
