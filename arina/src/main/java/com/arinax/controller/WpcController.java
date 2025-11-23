package com.arinax.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.playloads.WpcDto;
import com.arinax.services.WpcService;

@RestController
@RequestMapping("/api/v1/wpc")
public class WpcController {

    @Autowired
    private WpcService wpcService;

    // save subscription token from web
    @PostMapping("/user/{userId}")
    public ResponseEntity<WpcDto> createWpc(
            @RequestBody WpcDto wpcDto,
            @PathVariable Integer userId) {
        
        WpcDto created = wpcService.createWpc(wpcDto, userId);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    // get all tokens for a user (optional)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WpcDto>> getAllForUser(@PathVariable Integer userId) {
        List<WpcDto> tokens = wpcService.getAllForUser(userId);
        return ResponseEntity.ok(tokens);
    }
}

