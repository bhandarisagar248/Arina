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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.entities.Video;
import com.arinax.entities.Video.VideoStatus;
import com.arinax.playloads.ApiResponse;
import com.arinax.playloads.VideoDto;
import com.arinax.playloads.VideoResponse;
import com.arinax.playloads.VideoDto;
import com.arinax.services.VideoService;

@RestController
@RequestMapping("/api/v1/videos")
public class VideoController {

	@Autowired
	private VideoService videoService;
	
	
	@GetMapping("/status/{status}/game/{gameId}")
    public ResponseEntity<List<VideoDto>> getVideosByStatusAndGame(
            @PathVariable("status") Video.VideoStatus status,
            @PathVariable("gameId") Integer gameId) {
        
        List<VideoDto> videos = videoService.getVideosByStatusAndGame(status, gameId);
        return ResponseEntity.ok(videos);
    }
	
	@GetMapping("/status")
	public ResponseEntity<List<VideoDto>> getVideosByStatus(@RequestParam VideoStatus status) {
	    List<VideoDto> videos = videoService.getVideosByStatus(status);
	    return ResponseEntity.ok(videos);
	}
	
	//create
	@PostMapping("/game/{gameId}")
	public ResponseEntity<VideoDto> createVideo(@RequestBody VideoDto videoDto,
			@PathVariable Integer gameId) {
		VideoDto createVideo = this.videoService.createVideo(videoDto, gameId);
		return new ResponseEntity<VideoDto>(createVideo, HttpStatus.CREATED);
	}

	// Update
    @PutMapping("/{videoId}")
    public ResponseEntity<VideoDto> updateVideo(
            @RequestBody VideoDto videoDto,
            @PathVariable Integer videoId) {

        VideoDto updatedVideo = this.videoService.updateVideo(videoDto, videoId);
        return ResponseEntity.ok(updatedVideo);
    }

    // Delete
    @DeleteMapping("/{videoId}")
    public ResponseEntity<ApiResponse> deleteVideo(@PathVariable Integer videoId) {
        this.videoService.deleteVideo(videoId);
        return new ResponseEntity<>(new ApiResponse("Video deleted successfully", true), HttpStatus.OK);
    }
    
    // Get one Video
    @GetMapping("/{videoId}")
    public ResponseEntity<VideoDto> getVideo(@PathVariable Integer videoId) {
        VideoDto videoDto = this.videoService.getVideoById(videoId);
        return ResponseEntity.ok(videoDto);
    }

    // Get all videos (pagination + sorting)
    @GetMapping("/")
    public ResponseEntity<VideoResponse> getAllVideos(
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) Integer pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "5", required = false) Integer pageSize,
            @RequestParam(value = "SORT_BY_VIDEO", defaultValue = "videoId", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir) {

        VideoResponse response = this.videoService.getAllVideos(pageNumber, pageSize, sortBy, sortDir);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    
 // Get Videos by game
    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<VideoDto>> getVideosByGame(@PathVariable Integer gameId) {
        List<VideoDto> videos = this.videoService.getVideosByGame(gameId);
        return new ResponseEntity<>(videos, HttpStatus.OK);
    }
}
