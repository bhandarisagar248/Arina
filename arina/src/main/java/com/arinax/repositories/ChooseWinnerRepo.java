package com.arinax.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arinax.entities.ChooseWinner;

public interface ChooseWinnerRepo extends JpaRepository<ChooseWinner,Integer>{

	List<ChooseWinner> findByParentTypeAndParentId(String parentType, Integer parentId);
}
