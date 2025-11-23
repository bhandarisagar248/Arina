package com.arinax.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arinax.entities.Game;
import com.arinax.entities.Video;
import com.arinax.entities.Video.VideoStatus;



public interface VideoRepo  extends JpaRepository<Video, Integer> {

	List<Video> findByGame(Game game);	
	//List<Video> findByStatus(VideoStatus pending);
	Page<Video> findByStatus(Video.VideoStatus status, Pageable pageable);
	//List<Video> findByStatus(VideoStatus pending);
	
	@Query("SELECT r FROM Video r WHERE r.status = :status AND r.createdAt >= :cutoffTime")
	List<Video> findRecentPendingVideos(@Param("status") Video.VideoStatus status, @Param("cutoffTime") LocalDateTime cutoffTime);
	
	List<Video> findByStatus(Video.VideoStatus status);
	List<Video> findByStatusAndStartAtBefore(VideoStatus upcomming, LocalDateTime now);
	List<Video> findByStatusAndGame_GameId(Video.VideoStatus status, Integer gameId);

}
