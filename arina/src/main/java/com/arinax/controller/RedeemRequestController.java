package com.arinax.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import com.arinax.playloads.RedeemRequestDto;
import com.arinax.services.RedeemRequestService;


@RestController
@RequestMapping("/api/v1")
public class RedeemRequestController {

	@Autowired
    private RedeemRequestService redeemService;
	 private static final Logger logger = LoggerFactory.getLogger(RedeemRequestController.class);
	
	    // Admin: Get all pending
	 // Admin: Get all requests (optional status filter)
	    @GetMapping("/redeem/admin/requests")
	    public ResponseEntity<List<RedeemRequestDto>> getAllRequests(
	            @RequestParam(value = "status", required = false) String status) {
	        return ResponseEntity.ok(redeemService.getAllRequests(status));
	    }
	 
	// ✅ 1. User redemption request (create redeem request)
	@PostMapping("/redeem/user/{userId}")
	public ResponseEntity<RedeemRequestDto> redeemBalance(
	        @PathVariable Integer userId,
	        @RequestBody RedeemRequestDto requestDto) {

	    // पूरा object print गर्ने
	    logger.info("Redeem Request DTO: {}", requestDto);

	    RedeemRequestDto dto = redeemService.RedeemBalance(requestDto, userId, requestDto.getAmount());
	    return new ResponseEntity<>(dto, HttpStatus.CREATED);
	}

//    @PostMapping("/user/{userId}")
//    public ResponseEntity<RedeemRequestDto> redeemBalance(
//            @PathVariable Integer userId,
//            @RequestBody RedeemRequestDto requestDto) {
//
//        RedeemRequestDto dto = redeemService.RedeemBalance(requestDto, userId, requestDto.getAmount());
//        return new ResponseEntity<>(dto, HttpStatus.CREATED);
//    }


    // ✅ 2. Admin approves a redeem request
    @PutMapping("/redeem/admin/approve/{requestId}")
    public ResponseEntity<String> approveRedeem(@PathVariable Long requestId) {
        redeemService.approveRedeemRequest(requestId);
        return ResponseEntity.ok("Redeem request approved successfully.");
    }
	
	



    // User: Get pending by userId
    @GetMapping("/redeem/user/{userId}/pending")
    public ResponseEntity<List<RedeemRequestDto>> getUserPending(@PathVariable Integer userId) {
        return ResponseEntity.ok(redeemService.getUserPendingRequests(userId));
    }

    // User: Get approved by userId
    @GetMapping("/redeem/user/{userId}/approved")
    public ResponseEntity<List<RedeemRequestDto>> getUserApproved(@PathVariable Integer userId) {
        return ResponseEntity.ok(redeemService.getUserApprovedRequests(userId));
    }
}
