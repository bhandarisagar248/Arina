package com.arinax.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.arinax.entities.Topup;
public interface TopupRepo extends JpaRepository<Topup,Integer>{

	 List<Topup> findByStatus(Topup.TopupStatus status);
	 List<Topup> findByStatusAndUser_Id(Topup.TopupStatus status, Integer userId);
}
