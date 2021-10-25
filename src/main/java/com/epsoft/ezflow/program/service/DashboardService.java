package com.epsoft.ezflow.program.service;

import org.springframework.http.ResponseEntity;

public interface DashboardService {
		
	ResponseEntity<?> getAllProjectStatus() throws Exception;

	ResponseEntity<?> getProjectProgressByDuration(Long duration) throws Exception;

	ResponseEntity<?> getProjectCompletionDuration(Long duration) throws Exception;

	ResponseEntity<?> getUpcomingDueDates() throws Exception;

	ResponseEntity<?> getEffortExpenditureAnalysis() throws Exception;
	
	Long getProcessChanged() throws Exception;

	ResponseEntity<?> getPendingApprovals(Long duration) throws Exception;

	ResponseEntity<?> getActivityStream() throws Exception;

}
