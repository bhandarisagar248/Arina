package com.arinax.services;

import java.util.List;

import com.arinax.entities.FullMapApproval.ApprovedStatus;
import com.arinax.playloads.FullMapApprovalDto;
import com.arinax.playloads.RoomCredentialsDto;

public interface FullMapApprovalService {

	FullMapApprovalDto createFullMapApproval(FullMapApprovalDto fullMapApprovalDto, Integer fullMapId, Integer userId);

	//List<FullMapApprovalDto> getAllApprovalsByFullMapId(Integer fullMapId);

	FullMapApprovalDto approveFullMapRequest(Integer fullMapAppId);

	//List<FullMapApprovalDto> getAllApprovedApprovalsByFullMapId(Integer fullMapId);

	List<FullMapApprovalDto> getApprovalsByFullMapIdAndStatus(Integer fullMapId, ApprovedStatus status);

	RoomCredentialsDto getIDPWByApprovalId(Integer fullMapAppId);

	FullMapApprovalDto getfullMapApprovalById(Integer fullMapAppId);

}
