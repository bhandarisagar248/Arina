package com.arinax.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arinax.entities.User;
import com.arinax.entities.Wpc;

public interface WpcRepo extends JpaRepository<Wpc,Integer>{
	List<Wpc> findByUser_Id(Integer userId);


	 Optional<Wpc> findByUserAndSubscriptionToken(User user, String subscriptionToken);
}
