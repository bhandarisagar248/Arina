package com.arinax.services;

import java.security.Principal;
import java.util.List;

import com.arinax.entities.Report.ReportStatus;
import com.arinax.playloads.ReportDto;

public interface ReportService {

	ReportDto createReport(ReportDto reportDto,Principal principal);

	List<ReportDto> getReportsByStatus(String statusStr);

	ReportDto updateReportStatus(Integer reportId, ReportStatus status);

	//ReportDto createReport(ReportDto reportDto, Integer userId);

}
