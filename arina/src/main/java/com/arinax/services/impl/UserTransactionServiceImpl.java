package com.arinax.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arinax.entities.UserTransaction;
import com.arinax.playloads.UserTransactionDto;
import com.arinax.repositories.UserTransactionRepo;


@Service
public class UserTransactionServiceImpl {


	@Autowired
    private  UserTransactionRepo userTransactionRepo;

    public List<UserTransactionDto> getStatementForUser(Integer userId) {
        List<UserTransaction> transactions = userTransactionRepo.findByUser_IdOrderByDateTimeDesc(userId);

        return transactions.stream().map(this::convertToDto).toList();
    }

    // यदि user अनुसार पनि filter गर्न चाहियो भने
    public List<UserTransactionDto> getTransactionsByUserAndType(Integer userId, String type) {
    	 List<UserTransaction> transactions  = userTransactionRepo.findByUserIdAndType(userId, type);
    	 return transactions.stream().map(this::convertToDto).toList();
    }
    
    public List<UserTransactionDto> getTransactionsByUserAndReason(Integer userId, String reason) {
   	 List<UserTransaction> transactions  = userTransactionRepo.findByUserIdAndReason(userId, reason);
   	 return transactions.stream().map(this::convertToDto).toList();
   }
    
    private UserTransactionDto convertToDto(UserTransaction transaction) {
        UserTransactionDto dto = new UserTransactionDto();
        dto.setTransactionId(transaction.getTransactionId());
        dto.setUserId(transaction.getUser().getId()); // ✅ only ID
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setReason(transaction.getReason());
        dto.setDateTime(transaction.getDateTime());
        return dto;
    }
}
