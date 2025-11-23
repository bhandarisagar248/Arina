package com.arinax.services.impl;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.arinax.entities.Game;
import com.arinax.entities.Video;
import com.arinax.entities.Video;
import com.arinax.entities.Video.VideoStatus;
import com.arinax.exceptions.ApiException;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.VideoDto;
import com.arinax.playloads.VideoResponse;
import com.arinax.playloads.VideoDto;
import com.arinax.playloads.VideoResponse;
import com.arinax.repositories.GameRepo;

import com.arinax.repositories.VideoRepo;
import com.arinax.services.VideoService;

@Service
public class VideoServiceImpl implements VideoService{

	 @Autowired
	    private VideoRepo videoRepo;

	    @Autowired
	    private ModelMapper modelMapper;


	    @Autowired
	    private GameRepo gameRepo;
	    
	    
	    @Override
	    public List<VideoDto> getVideosByStatusAndGame(Video.VideoStatus status, Integer gameId) {
	        List<Video> videos = videoRepo.findByStatusAndGame_GameId(status, gameId);
	        return videos.stream()
	                .map(video -> modelMapper.map(video, VideoDto.class))
	                .collect(Collectors.toList());
	    }


	    // प्रत्येक 1 मिनेटमा check गर्ने
	    @Scheduled(fixedRate = 60000)
	    public void updateUpcomingVideos() {
	        LocalDateTime now = LocalDateTime.now();

	        // Upcoming status भएका जुन video को startAt पुगिसक्यो
	        List<Video> videos = videoRepo.findByStatusAndStartAtBefore(
	                Video.VideoStatus.UPCOMMING, now
	        );

	        if (!videos.isEmpty()) {
	            videos.forEach(video -> video.setStatus(Video.VideoStatus.PUBLISHED));
	            videoRepo.saveAll(videos);
	            System.out.println("Updated " + videos.size() + " videos to PUBLISHED");
	        }
	    }
	    
	    
	@Override
	public VideoDto createVideo(VideoDto videoDto, Integer gameId) {
		 Game game = this.gameRepo.findById(gameId)
		            .orElseThrow(() -> new ResourceNotFoundException("Game", "game id ", gameId));
		    
		    Video video = this.modelMapper.map(videoDto, Video.class);
		    video.setCreatedAt(LocalDateTime.now());
		    video.setVideoLink(videoDto.getVideoLink());
		    
		    if (videoDto.getStatus() == null) {
		        throw new IllegalArgumentException("Status cannot be null");
		    }

		    boolean isValid = Arrays.stream(Video.VideoStatus.values())
		            .anyMatch(s -> s.name().equals(videoDto.getStatus().name()));

		    if (!isValid) {
		        throw new ApiException("Invalid status value: " + videoDto.getStatus());
		    }

		   // video.setStatus(Video.VideoStatus.valueOf(videoDto.getStatus().name()));

		    Video.VideoStatus status = Video.VideoStatus.valueOf(videoDto.getStatus().name());
		    video.setStatus(status);

		    // Special handling based on status
		    if (status == Video.VideoStatus.UPCOMMING) {
		        if (videoDto.getStartAt() == null) {
		            throw new ApiException("Start time is required for UPCOMMING videos");
		        }
		        video.setStartAt(videoDto.getStartAt());
		    } else if (status == Video.VideoStatus.PUBLISHED) {
		        video.setStartAt(LocalDateTime.now()); // optional: set publish time
		    }

		    
		    video.setGame(game);
		    
		    Video savedVideo = videoRepo.save(video);
		    return this.modelMapper.map(savedVideo, VideoDto.class);
	}

	@Override
	public VideoDto updateVideo(VideoDto videoDto, Integer videoId) {
		Video video = this.videoRepo.findById(videoId)
	            .orElseThrow(() -> new ResourceNotFoundException("Video", "videoId", videoId));

		 Optional.ofNullable(videoDto.getVideoLink()).ifPresent(video::setVideoLink);
		 
		 // Update status if provided
		    if (videoDto.getStatus() != null) {
		        boolean isValid = Arrays.stream(Video.VideoStatus.values())
		                .anyMatch(s -> s.name().equals(videoDto.getStatus().name()));

		        if (!isValid) {
		            throw new ApiException("Invalid status value: " + videoDto.getStatus());
		        }

		        video.setStatus(Video.VideoStatus.valueOf(videoDto.getStatus().name()));
		    }

		    Video updatedVideo = this.videoRepo.save(video);
		    return this.modelMapper.map(updatedVideo, VideoDto.class);
		}
	
	
	@Override
	public void deleteVideo(Integer videoId) {
		Video video = this.videoRepo.findById(videoId)
	            .orElseThrow(() -> new ResourceNotFoundException("Video", "videoId", videoId));
	    this.videoRepo.delete(video);
	}

	@Override
	public VideoDto getVideoById(Integer videoId) {
		Video video = this.videoRepo.findById(videoId)
	            .orElseThrow(() -> new ResourceNotFoundException("Video", "videoId", videoId));
	    return this.modelMapper.map(video, VideoDto.class);
	}
	@Override
	public VideoResponse getAllVideos(Integer pageNumber, Integer pageSize, String sortBy, String sortDir) {
		 Sort sort = (sortDir.equalsIgnoreCase("asc")) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
		    Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

		   
		    //Page<Video> pageVideo = this.videoRepo.findByStatus(Video.VideoStatus.PUBLISHED, pageable);
		    Page<Video> pageVideo = this.videoRepo.findAll(pageable);

		    List<Video> allVideos = pageVideo.getContent();
		    List<VideoDto> videoDtos = allVideos.stream()
		            .map(video -> this.modelMapper.map(video, VideoDto.class))
		            .collect(Collectors.toList());

		    VideoResponse videoResponse = new VideoResponse();
		    videoResponse.setContent(videoDtos);
		    videoResponse.setPageNumber(pageVideo.getNumber());
		    videoResponse.setPageSize(pageVideo.getSize());
		    videoResponse.setTotalElements(pageVideo.getTotalElements());
		    videoResponse.setTotalPages(pageVideo.getTotalPages());
		    videoResponse.setLastPage(pageVideo.isLast());

		    return videoResponse;
	}

	@Override
	public List<VideoDto> getVideosByGame(Integer gameId) {
		  Game cat = this.gameRepo.findById(gameId)
	                .orElseThrow(() -> new ResourceNotFoundException("Game", "game id", gameId));
	        List<Video> videos = this.videoRepo.findByGame(cat);

	        List<VideoDto> videoDtos = videos.stream().map((video) -> this.modelMapper.map(video, VideoDto.class))
	                .collect(Collectors.toList());

	        return videoDtos;
	}


//
//	@Override
//	public List<VideoDto> searchVideos(Double entryFee, String gameType) {
//		// TODO Auto-generated method stub
//		return null;
//	}

	@Override
	public List<VideoDto> getVideosByStatus(VideoStatus status) {
		 List<Video> videos = videoRepo.findByStatus(status);
		    return videos.stream()
		            .map(video -> modelMapper.map(video, VideoDto.class))
		            .collect(Collectors.toList());
		}


}
