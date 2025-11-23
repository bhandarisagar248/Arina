package com.arinax.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.playloads.RevenueDto;
import com.arinax.services.RevenueService;

@RestController
@RequestMapping("/api/v1/revenue")
public class RevenueController {

    @Autowired
    private RevenueService revenueService;

    // ===== Deposit & Withdraw =====
    @PostMapping("/deposit")
    public ResponseEntity<RevenueDto> deposit(@RequestParam Double amount) {
        return ResponseEntity.ok(revenueService.deposit(amount));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<RevenueDto> withdraw(@RequestParam Double amount) {
        return ResponseEntity.ok(revenueService.withdraw(amount));
    }

    // ===== Reports =====
    @GetMapping("/today")
    public ResponseEntity<List<RevenueDto>> getTodayRevenue() {
        return ResponseEntity.ok(revenueService.getTodayRevenue());
    }

    @GetMapping("/weekly")
    public ResponseEntity<List<RevenueDto>> getWeeklyRevenue() {
        return ResponseEntity.ok(revenueService.getWeeklyRevenue());
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<RevenueDto>> getMonthlyRevenue() {
        return ResponseEntity.ok(revenueService.getMonthlyRevenue());
    }

    @GetMapping("/yearly")
    public ResponseEntity<List<RevenueDto>> getYearlyRevenue() {
        return ResponseEntity.ok(revenueService.getYearlyRevenue());
    }
}
