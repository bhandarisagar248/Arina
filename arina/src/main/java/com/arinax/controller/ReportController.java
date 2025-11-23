package com.arinax.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arinax.entities.Report;
import com.arinax.playloads.MapDto;
import com.arinax.playloads.ReportDto;
import com.arinax.services.ReportService;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

//    @PostMapping("/user/{userId}")
//    public ResponseEntity<ReportDto> createReport(@RequestBody ReportDto reportDto, @PathVariable Integer userId) {
//        ReportDto created = reportService.createReport(reportDto, userId);
//        return new ResponseEntity<ReportDto>(created, HttpStatus.CREATED);
//    }
    
    @PostMapping("/")
    public ResponseEntity<ReportDto> createReport(@RequestBody ReportDto reportDto,Principal principal) {
        ReportDto created = reportService.createReport(reportDto, principal);
        return new ResponseEntity<ReportDto>(created, HttpStatus.CREATED);
    }

    // Get reports by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ReportDto>> getReportsByStatus(@PathVariable String status) {
        List<ReportDto> list = reportService.getReportsByStatus(status);
        return ResponseEntity.ok(list);
    }
    
    @PutMapping("/{reportId}/status/{status}")
    public ResponseEntity<ReportDto> updateReportStatus(
            @PathVariable Integer reportId,
            @PathVariable Report.ReportStatus status) {
        
        ReportDto updated = reportService.updateReportStatus(reportId, status);
        return ResponseEntity.ok(updated);
    }

}

