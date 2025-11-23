package com.arinax.services;

import java.security.Principal;
import java.util.List;

import com.arinax.entities.Topup.TopupStatus;
import com.arinax.playloads.TopupDto;

public interface TopupService {


	TopupDto createTopUp(TopupDto topupDto, Integer gameId,Principal principal);

	List<TopupDto> getAllTopupsByStatus(TopupStatus status);

	List<TopupDto> getAllTopupsByStatusAndUser(TopupStatus status, Integer userId);

	TopupDto approvedTopup(Integer topupId, Principal principal);

	TopupDto rejectTopup(Integer topupId, Principal principal);
	


}
