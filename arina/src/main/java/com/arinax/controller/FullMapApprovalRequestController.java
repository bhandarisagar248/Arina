package com.arinax.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.entities.FullMapApproval;
import com.arinax.playloads.FullMapApprovalDto;
import com.arinax.playloads.RoomCredentialsDto;
import com.arinax.playloads.TurnmentApprovalDto;
import com.arinax.services.FullMapApprovalService;
import com.arinax.services.TurnmentApprovalService;
//getby gameid,solo/duwo/sqart===fullmap
@RestController
@RequestMapping("/api/v1/fullmapApp")
public class FullMapApprovalRequestController {

	  @Autowired
	    private FullMapApprovalService fullMapApprovalService;

	// GET - user get
	 	@GetMapping("/{fullMapAppId}")
	 	public ResponseEntity<FullMapApprovalDto> getFullMapApprovalById(@PathVariable Integer fullMapAppId) {
	 		return ResponseEntity.ok(this.fullMapApprovalService.getfullMapApprovalById(fullMapAppId));
	 	}
	  
	  
	  @GetMapping("/{fullMapId}/idpw")
		public ResponseEntity<RoomCredentialsDto> getRoomCredentials(@PathVariable Integer fullMapId) {
		    return ResponseEntity.ok(fullMapApprovalService.getIDPWByApprovalId(fullMapId));
		}
	  
	  
	  @GetMapping("/fullmap/{fullMapId}")
	    public ResponseEntity<List<FullMapApprovalDto>> getApprovalsByFullMapIdAndStatus(
	            @PathVariable Integer fullMapId,
	            @RequestParam FullMapApproval.ApprovedStatus status
	    ) {
	        List<FullMapApprovalDto> approvals =
	                fullMapApprovalService.getApprovalsByFullMapIdAndStatus(fullMapId, status);
	        return ResponseEntity.ok(approvals);
	    }
	  
	    // 1. Create a new fullmap Approval Request
	    @PostMapping("/create/{fullMapId}/user/{userId}")
	    public ResponseEntity<FullMapApprovalDto> createTurnmentApproval(
	            @RequestBody FullMapApprovalDto dto,
	            @PathVariable Integer fullMapId,
	            @PathVariable Integer userId) {
	        FullMapApprovalDto created = fullMapApprovalService.createFullMapApproval(dto, fullMapId, userId);
	        	
	        return new ResponseEntity<>(created, HttpStatus.CREATED);
	    }
	    
	    // 2. Get all pending approvals by postId
//	    @GetMapping("/pending/{fullMapId}")
//	    public ResponseEntity<List<FullMapApprovalDto>> getAllPendingApprovals(@PathVariable Integer fullMapId) {
//	        List<FullMapApprovalDto> list = fullMapApprovalService.getAllApprovalsByFullMapId(fullMapId);
//	        return new ResponseEntity<>(list, HttpStatus.OK);
//	    }

	    // 3. Approve a specific tournament approval request
	    @PutMapping("/approve/{fullMapAppId}")
	    public ResponseEntity<FullMapApprovalDto> approvePostRequest(@PathVariable Integer fullMapAppId) {
	        FullMapApprovalDto approved = fullMapApprovalService.approveFullMapRequest(fullMapAppId);
	        return new ResponseEntity<>(approved, HttpStatus.OK);
	    }
}
