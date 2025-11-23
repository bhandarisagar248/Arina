package com.arinax.services.impl;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arinax.entities.Room;
import com.arinax.entities.User;
import com.arinax.entities.Wpc;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.RoomDto;
import com.arinax.playloads.WpcDto;
import com.arinax.repositories.UserRepo;
import com.arinax.repositories.WpcRepo;
import com.arinax.services.WpcService;


@Service
public class WpcServiceImpl implements WpcService{

	 @Autowired
	    private WpcRepo wpcRepo;

	    @Autowired
	    private ModelMapper modelMapper;


	    @Autowired
	    private UserRepo userRepo;
	    
	    
	@Override
	public WpcDto createWpc(WpcDto wpcDto, Integer userId) {
		User user = this.userRepo.findById(userId)
	            .orElseThrow(() -> new ResourceNotFoundException("User ", "User id", userId));
		  // check if subscriptionToken already exists for this user
	    Optional<Wpc> existing = wpcRepo.findByUserAndSubscriptionToken(user, wpcDto.getSubscriptionToken());
	    if (existing.isPresent()) {
	        // return existing row as response
	        return this.modelMapper.map(existing.get(), WpcDto.class);
	    }

		Wpc wpc = this.modelMapper.map(wpcDto, Wpc.class);
		wpc.setUser(user);
		wpc.setSubscriptionToken(wpcDto.getSubscriptionToken());
		    
		Wpc savedWpc = wpcRepo.save(wpc);
		    return this.modelMapper.map(savedWpc, WpcDto.class);
	}
	@Override
	public List<WpcDto> getAllForUser(Integer userId) {
	    List<Wpc> list = wpcRepo.findByUser_Id(userId);
	    return list.stream()
	               .map(w -> modelMapper.map(w, WpcDto.class))
	               .toList();
	}

}
