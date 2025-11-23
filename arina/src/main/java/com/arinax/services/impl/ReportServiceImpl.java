package com.arinax.services.impl;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arinax.entities.Report;
import com.arinax.entities.Report.ReportStatus;
import com.arinax.entities.User;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.ReportDto;
import com.arinax.repositories.ReportRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.services.ReportService;
@Service
public class ReportServiceImpl implements ReportService{

	@Autowired
    private ReportRepo reportRepo;
	
	@Autowired
	private UserRepo userRepo;

    @Autowired
    private ModelMapper modelMapper;

    // Create report
//    @Override
//    public ReportDto createReport(ReportDto reportDto,Integer userId) {
//        Report report = modelMapper.map(reportDto, Report.class);
//       
//        User user = this.userRepo.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("User ", "User id", userId));
//
//        report.setStatus(Report.ReportStatus.PENDING); // default
//        report.setCreatedAt(LocalDateTime.now());
//        report.setUser(user);
//        Report saved = reportRepo.save(report);
//        return modelMapper.map(saved, ReportDto.class);
//    }
    
    @Override
    public ReportDto createReport(ReportDto reportDto,Principal principal) {
    	
        Report report = modelMapper.map(reportDto, Report.class);
       
        User user = this.userRepo.findByEmail(principal.getName())
	            .orElseThrow(() -> new ResourceNotFoundException(User.class, "email", principal.getName()));

        report.setStatus(Report.ReportStatus.PENDING); // default
        report.setCreatedAt(LocalDateTime.now());
        report.setUser(user);
        Report saved = reportRepo.save(report);
        return modelMapper.map(saved, ReportDto.class);
    }
   

    // Get by status
    @Override
    public List<ReportDto> getReportsByStatus(String statusStr) {
        Report.ReportStatus status = Report.ReportStatus.valueOf(statusStr.toUpperCase());
        List<Report> reports = reportRepo.findByStatus(status);
        return reports.stream()
                      .map(r -> modelMapper.map(r, ReportDto.class))
                      .collect(Collectors.toList());
    }


	@Override
	public ReportDto updateReportStatus(Integer reportId, ReportStatus status) {
		 Report report = reportRepo.findById(reportId)
		            .orElseThrow(() -> new ResourceNotFoundException("Report", "id", reportId));

		    report.setStatus(status);   // update only status
		    Report saved = reportRepo.save(report);

		    return modelMapper.map(saved, ReportDto.class);
	}
	
	public List<ReportDto> getReportsByParent(String parentType, Integer parentId) {
	    List<Report> reports = reportRepo.findByParentTypeAndParentId(parentType, parentId);
	    return reports.stream()
	                  .map(r -> modelMapper.map(r, ReportDto.class))
	                  .collect(Collectors.toList());
	}

}
