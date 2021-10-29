package com.epsoft.ezflow.program.service;

import java.util.HashMap;

import org.springframework.http.ResponseEntity;

public interface DashboardService {
		
	ResponseEntity<?> getAllProjectStatus(String roles, String name, String email) throws Exception;

	ResponseEntity<?> getProjectProgressByDuration(String duration, String roles, String name, String email) throws Exception;

	ResponseEntity<?> getProjectCompletionDuration(String duration, String roles, String name, String email) throws Exception;

	ResponseEntity<?> getUpcomingDueDates(String roles, String name, String email) throws Exception;

	ResponseEntity<?> getEffortExpenditureAnalysis() throws Exception;
	
	HashMap<String,Integer> getProjectsTasksProcessChanged(String roles, String name,String email) throws Exception;

	ResponseEntity<?> getPendingApprovals(String roles,String duration) throws Exception;

	ResponseEntity<?> getActivityStream(String duration) throws Exception;

	

}
