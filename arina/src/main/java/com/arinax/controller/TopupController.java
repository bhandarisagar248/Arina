package com.arinax.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.entities.Topup;
import com.arinax.playloads.TopupDto;
import com.arinax.services.TopupService;

@RestController
@RequestMapping("/api/v1/topup")
public class TopupController {

    @Autowired
    private TopupService topupService;

    // ✅ Create Topup
    @PostMapping("/game/{gameId}/created")
    public ResponseEntity<TopupDto> createTopup(
            @RequestBody TopupDto dto,
            @PathVariable Integer gameId,
            Principal principal) {

        TopupDto topupDto = this.topupService.createTopUp(dto, gameId, principal);
        return new ResponseEntity<>(topupDto, HttpStatus.CREATED);
    }
    
    
    // ❌ Reject topup
    @PutMapping("/{topupId}/reject")
    public ResponseEntity<TopupDto> rejectTopup(
            @PathVariable Integer topupId,
            Principal principal) {

        TopupDto rejected = topupService.rejectTopup(topupId, principal);
        return ResponseEntity.ok(rejected);
    }

    @PutMapping("/{topupId}/approve")
    public ResponseEntity<TopupDto> approveTopup(
            @PathVariable Integer topupId,
            Principal principal) {

        TopupDto approved = topupService.approvedTopup(topupId, principal);
        return ResponseEntity.ok(approved);
    }
    // ✅ Get all topups by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TopupDto>> getAllTopupsByStatus(@PathVariable Topup.TopupStatus status) {
        List<TopupDto> topups = topupService.getAllTopupsByStatus(status);
        return ResponseEntity.ok(topups);
    }

    // ✅ Get all topups by status + userId
    @GetMapping("/status/{status}/user/{userId}")
    public ResponseEntity<List<TopupDto>> getAllTopupsByStatusAndUser(
            @PathVariable Topup.TopupStatus status,
            @PathVariable Integer userId) {

        List<TopupDto> topups = topupService.getAllTopupsByStatusAndUser(status, userId);
        return ResponseEntity.ok(topups);
    }
}
