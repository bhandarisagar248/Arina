package com.arinax.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arinax.entities.RoomApprovalRequest;
import com.arinax.entities.TurnmentApproval;

public interface TurnmentApprovalRepo extends JpaRepository<TurnmentApproval,Integer>{

	List<TurnmentApproval> findByPost_PostIdAndStatusOrderByRequestAtAsc(Integer postId, TurnmentApproval.ApprovedStatus status);

	//Optional<TurnmentApproval> findByPost_PostIdAnd_UserId(Integer postId, Integer userId);
	Optional<TurnmentApproval> findByPost_PostIdAndUser_Id(Integer postId, Integer userId);

}
