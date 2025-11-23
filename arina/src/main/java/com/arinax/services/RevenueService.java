package com.arinax.services;

import java.util.List;

import com.arinax.playloads.RevenueDto;

public interface RevenueService {
 
    List<RevenueDto> getTodayRevenue();
    List<RevenueDto> getWeeklyRevenue();
    List<RevenueDto> getMonthlyRevenue();
    List<RevenueDto> getYearlyRevenue();
  
    
    
	RevenueDto deposit(Double amount);//
	RevenueDto withdraw(Double amount);//
}

