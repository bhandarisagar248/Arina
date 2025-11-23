package com.arinax.controller;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.arinax.playloads.ApiResponse;
import com.arinax.playloads.UserDto;
import com.arinax.playloads.UserSocketHandler;
import com.arinax.playloads.UserTransactionDto;

import com.arinax.services.MinioService;
import com.arinax.services.UserService;
import com.arinax.services.impl.UserTransactionServiceImpl;



import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/v1/users")
public class UserController {

	@Autowired
	private UserService userService;

	@Autowired
	private MinioService minioService;
	
	
	
    // userId र reason अनुसार transaction ल्याउने
    @GetMapping("/{userId}/reason/{reason}")
    public ResponseEntity<List<UserTransactionDto>> getTransactionsByUserAndReason(
            @PathVariable Integer userId,
            @PathVariable String reason) {
        List<UserTransactionDto> transactions = userTransactionService.getTransactionsByUserAndReason(userId, reason);
        return ResponseEntity.ok(transactions);
    }
    
//    @GetMapping("/{userId}/reason/{reason}/all")
//    public ResponseEntity<List<?>> getRedeemRequestsViaUserApi(
//            @PathVariable Integer userId,
//            @PathVariable String reason) {
//
//        // URL of RedeemRequestController API
//        String url = "http://localhost:8085/api/v1/redeem/admin/requests";
//
//        // Optional: you can add query params if needed
//        // For example: ?status=PENDING
//        ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);
//
//        return ResponseEntity.ok(response.getBody());
//    }	
	
	
	
	
	
//	@GetMapping("/online")
//    public Map<String, String> getOnlineUsers() {
//        return UserSocketHandler.getOnlineUsers();
//    }

//    Valid code to get only online user
    @GetMapping("/online")
    public Map<String, String> getOnlyOnlineUsers() {
        return UserSocketHandler.getOnlineUsers()
                .entrySet()
                .stream()
                .filter(e -> e.getValue().equalsIgnoreCase("online"))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }


//    to get offline users
@GetMapping("/offline")
public Map<String, String> getOnlyOfflineUsers() {
    return UserSocketHandler.getOnlineUsers()
            .entrySet()
            .stream()
            .filter(e -> e.getValue().startsWith("Last seen"))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
}



    @Autowired
	UserTransactionServiceImpl userTransactionService;
//	@GetMapping("/{userId}/statement")
//	public List<UserTransaction> getStatement(@PathVariable Integer userId) {
//	    return userTransactionRepo.findByUser_IdOrderByDateTimeDesc(userId);
//	}

	@GetMapping("/{userId}/statement")
	    public List<UserTransactionDto> getStatement(@PathVariable Integer userId) {
	        return userTransactionService.getStatementForUser(userId);
	    }
	
	
	 // userId र type अनुसार transaction ल्याउने
    @GetMapping("/{userId}/type/{type}")
    public ResponseEntity<List<UserTransactionDto>> getTransactionsByUserAndType(
            @PathVariable Integer userId,
            @PathVariable String type) {
        List<UserTransactionDto> transactions = userTransactionService.getTransactionsByUserAndType(userId, type);
        return ResponseEntity.ok(transactions);
    }


    
//    public ResponseEntity<List<UserTransactionDto>> getRedeemsByUserAndReason(
//            @PathVariable Integer userId,
//            @PathVariable String reason) {
//        List<UserTransactionDto> transactions = userTransactionService.getTransactionsByUserAndReason(userId, reason);
//        return ResponseEntity.ok(transactions);
//    }
//	
	// POST-create user
	@PostMapping("/")
	public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
		UserDto createUserDto = this.userService.createUser(userDto);
		return new ResponseEntity<>(createUserDto, HttpStatus.CREATED);
	}

	
	 @PutMapping("/{userId}/deviceToken")
	 public ResponseEntity<UserDto>updateDeviceToken(
			 @RequestBody UserDto userDto,
			 @PathVariable Integer userId){
		 UserDto updateUser=userService.updateDeviceToken(userDto, userId);
		 return ResponseEntity.ok(updateUser);
	 }
	// PUT- update user

	@PutMapping("/{userId}")
	public ResponseEntity<UserDto> updateUser(@Valid @RequestBody UserDto userDto, @PathVariable("userId") Integer uid) {
		UserDto updatedUser = this.userService.updateUser(userDto, uid);
		return ResponseEntity.ok(updatedUser);
	}
	
	@PutMapping("{userId}/addbalance")
	public ResponseEntity<UserDto> BalanceUpdate( @RequestBody UserDto userDto,
			 @PathVariable Integer userId) {

		UserDto updatedUser = this.userService.BalanceUpdate(userDto, userId);
		return ResponseEntity.ok(updatedUser);
	}

	//ADMIN
	// DELETE -delete user
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{userId}")
	public ResponseEntity<ApiResponse> deleteUser(@PathVariable("userId") Integer uid) {
		this.userService.deleteUser(uid);
		return new ResponseEntity<ApiResponse>(new ApiResponse("User deleted Successfully", true), HttpStatus.OK);
	}

	// GET - user get
	@GetMapping("/")
	public ResponseEntity<List<UserDto>> getAllUsers() {
		return ResponseEntity.ok(this.userService.getAllUsers());
	}

	// GET - user get
	@GetMapping("/{userId}")
	public ResponseEntity<UserDto> getSingleUser(@PathVariable Integer userId) {
		return ResponseEntity.ok(this.userService.getUserById(userId));
	}

	@PostMapping("/file/upload/{userId}")
	public ResponseEntity<UserDto> uploadUserFile(
	        @RequestPart("file") MultipartFile file,
	        @PathVariable Integer userId) {

	    try {
	        UserDto userDto = userService.getUserById(userId);
	        String fileName = minioService.uploadFile(file);
	        userDto.setImageName(fileName);
	        UserDto updatedUser = userService.updateUser(userDto, userId);
	        return ResponseEntity.ok(updatedUser);
	    } catch (Exception e) {   // IOException मात्र होइन, सबै Exception
	        e.printStackTrace();  // या logger.error("error", e);
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	    }
	}
	@GetMapping("/download/{fileName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String fileName) {
        try {
            return minioService.downloadFile(fileName); // direct call
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }}
	 
	@GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getUserByEmail(@PathVariable String email) {
        UserDto user = userService.getUserByEmail(email);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }
	
	//@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/role/{roleName}")
    public ResponseEntity<List<UserDto>> getUsersByRole(@PathVariable String roleName) {
        List<UserDto> users = userService.getUsersByRole(roleName);
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
	//-----------------ROles change----------------
	// @PreAuthorize("hasRole('ADMIN')")
	    @PostMapping("/addRole/email/{email}/role/{roleName}")
	    public ResponseEntity<ApiResponse> addRoleToUser(@PathVariable String email, @PathVariable String roleName) {
	        userService.addRoleToUser(email, roleName);
	        ApiResponse response = new ApiResponse("Role added successfully", true);
	        return ResponseEntity.status(HttpStatus.OK).body(response);
	    }

	    // minioService
}
