package com.arinax.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arinax.entities.FullMapApproval;



public interface FullMapApprovalRepo extends JpaRepository<FullMapApproval,Integer>{
	//findByFullMap_FullMapIdAndStatusOrderByRequestAtAsc
	List<FullMapApproval> findByFullMap_FullMapIdAndStatusOrderByRequestAtAsc(Integer fullMapId, FullMapApproval.ApprovedStatus status);
	
	Optional<FullMapApproval> findByFullMap_FullMapIdAndUser_Id(Integer fullMapId, Integer userId);

}
