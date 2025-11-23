package com.arinax.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arinax.entities.Revenue;

public interface RevenueRepo extends JpaRepository<Revenue, Long> {

	//List<Revenue> findByDateBetween(LocalDateTime start, LocalDateTime end);
	 List<Revenue> findAllByDateBetween(LocalDateTime start, LocalDateTime end);
	//Object findTopByOrderByDateDesc();
	 Optional<Revenue> findTopByOrderByDateDesc();
}
