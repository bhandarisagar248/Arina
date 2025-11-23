package com.arinax.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arinax.entities.Report;

public interface ReportRepo extends JpaRepository<Report,Integer>{
	 List<Report> findByStatus(Report.ReportStatus status);

	List<Report> findByParentTypeAndParentId(String parentType, Integer parentId);
}
