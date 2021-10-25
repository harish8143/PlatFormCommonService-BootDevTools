package com.epsoft.ezflow.program.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.service.DashboardService;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/dashboard")
public class DashboardController {
	
	public static Logger LOGGER = Logger.getLogger(DashboardController.class);
	
	@Autowired
	private DashboardService dashboardService;
	
	@GetMapping(value = "/getAllProjectStatus")
	public ResponseEntity<?> getAllProjectStatus() throws Exception {
		return dashboardService.getAllProjectStatus();
	}
	
	@GetMapping(value = "/getAllProjectProgress")
	public ResponseEntity<?> getAllProjectProgress(@RequestParam Long duration) throws Exception {
		return dashboardService.getProjectProgressByDuration(duration);
	}
	
	@GetMapping(value = "/getProjectCompletionDuration")
	public ResponseEntity<?> getProjectCompletionDuration(@RequestParam Long duration) throws Exception {
		return dashboardService.getProjectCompletionDuration(duration);
	}
	
	@GetMapping(value = "/getUpcomingDueDates")
	public ResponseEntity<?> getUpcomingDueDates() throws Exception {
		return dashboardService.getUpcomingDueDates();
	}
	
	@GetMapping(value = "/getEffortExpenditureAnalysis")
	public ResponseEntity<?> getEffortExpenditureAnalysis() throws Exception {
		return dashboardService.getEffortExpenditureAnalysis();
	}

	@GetMapping(value = "/getProcessChanged")
	public Long getProcessChanged() throws Exception {
		return dashboardService.getProcessChanged();
	}
	
	@GetMapping(value = "/getPendingApprovals")
	public ResponseEntity<?> getPendingApprovals(@RequestParam Long duration) throws Exception {
		return dashboardService.getPendingApprovals(duration);
	}
	
	@GetMapping(value = "/getActivityStream")
	public ResponseEntity<?> getActivityStream() throws Exception {
		return dashboardService.getActivityStream();
	}
}
