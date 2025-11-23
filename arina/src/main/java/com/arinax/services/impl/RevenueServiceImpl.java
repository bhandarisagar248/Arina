package com.arinax.services.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arinax.entities.Revenue;
import com.arinax.playloads.RevenueDto;
import com.arinax.repositories.RevenueRepo;
import com.arinax.services.RevenueService;

@Service
public class RevenueServiceImpl implements RevenueService {

    @Autowired
    private RevenueRepo revenueRepo;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public RevenueDto deposit(Double amount) {
        Revenue revenue = getLatestRevenue();
        revenue.setActualRevenue(revenue.getActualRevenue() + amount);
        revenue.setDate(LocalDateTime.now());
        revenue.setD(true);
        return modelMapper.map(revenueRepo.save(revenue), RevenueDto.class);
    }
    
    
    
    @Override
    public RevenueDto withdraw(Double amount) {
        Revenue revenue = getLatestRevenue();
        if (revenue.getActualRevenue() < amount) {
            throw new RuntimeException("Insufficient revenue balance");
        }
        revenue.setActualRevenue(revenue.getActualRevenue() - amount);
        revenue.setDate(LocalDateTime.now());
        revenue.setW(true);
        return modelMapper.map(revenueRepo.save(revenue), RevenueDto.class);
    }

    private List<RevenueDto> mapToDtoList(List<Revenue> revenues) {
        return revenues.stream()
                .map(r -> modelMapper.map(r, RevenueDto.class))
                .toList();
    }

    
    private Revenue getLatestRevenue() {
        return revenueRepo.findTopByOrderByDateDesc()
                .orElse(new Revenue(0.0, LocalDateTime.now()));
    }

    
    @Override
    public List<RevenueDto> getTodayRevenue() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);

        List<Revenue> revenues = revenueRepo.findAllByDateBetween(start, end);
        return mapToDtoList(revenues);
    }

    @Override
    public List<RevenueDto> getWeeklyRevenue() {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(DayOfWeek.MONDAY);
        LocalDateTime start = startOfWeek.atStartOfDay();
        LocalDateTime end = today.with(DayOfWeek.SUNDAY).atTime(LocalTime.MAX);

        List<Revenue> revenues = revenueRepo.findAllByDateBetween(start, end);
        return mapToDtoList(revenues);
    }
    @Override
    public List<RevenueDto> getMonthlyRevenue() {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDateTime start = startOfMonth.atStartOfDay();
        LocalDateTime end = today.withDayOfMonth(today.lengthOfMonth()).atTime(LocalTime.MAX);

        List<Revenue> revenues = revenueRepo.findAllByDateBetween(start, end);
        return mapToDtoList(revenues);
    }

    @Override
    public List<RevenueDto> getYearlyRevenue() {
        LocalDate today = LocalDate.now();
        LocalDate startOfYear = today.withDayOfYear(1);
        LocalDateTime start = startOfYear.atStartOfDay();
        LocalDateTime end = today.withDayOfYear(today.lengthOfYear()).atTime(LocalTime.MAX);

        List<Revenue> revenues = revenueRepo.findAllByDateBetween(start, end);
        return mapToDtoList(revenues);
    }

    
}
