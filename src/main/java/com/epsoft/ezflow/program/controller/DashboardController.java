package com.epsoft.ezflow.program.controller;

import java.util.HashMap;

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
	public ResponseEntity<?> getAllProjectStatus(@RequestParam String roles, @RequestParam String name,
			@RequestParam String email) throws Exception {
		return dashboardService.getAllProjectStatus(roles,name,email);
	}
	
	@GetMapping(value = "/getAllTaskStatus")
	public ResponseEntity<?> getAllTaskStatus(@RequestParam String roles, @RequestParam String name,
			@RequestParam String email) throws Exception {
		return dashboardService.getAllTaskStatus(roles,name,email);
	}
	
	@GetMapping(value = "/getAllProjectProgress")
	public ResponseEntity<?> getAllProjectProgress(@RequestParam String duration, @RequestParam String roles ,@RequestParam String name,
			@RequestParam String email) throws Exception {
		return dashboardService.getProjectProgressByDuration(duration,roles,name,email);
	}
	
	@GetMapping(value = "/getAllTasksProgress")
	public ResponseEntity<?> getAllTasksProgress(@RequestParam String duration, @RequestParam String roles ,@RequestParam String name,
			@RequestParam String email) throws Exception {
		return dashboardService.getAllTasksProgressByDuration(duration,roles,name,email);
	}
	
	@GetMapping(value = "/getProjectCompletionDuration")
	public ResponseEntity<?> getProjectCompletionDuration(@RequestParam String duration, @RequestParam String roles, @RequestParam String name,
			@RequestParam String email) throws Exception {
		return dashboardService.getProjectCompletionDuration(duration,roles,name,email);
	}
	
	@GetMapping(value = "/getUpcomingDueDates")
	public ResponseEntity<?> getUpcomingDueDates(@RequestParam String roles,@RequestParam String name,@RequestParam String email) throws Exception {
		return dashboardService.getUpcomingDueDates(roles, name, email);
	}
	
	@GetMapping(value = "/getEffortExpenditureAnalysis")
	public ResponseEntity<?> getEffortExpenditureAnalysis(@RequestParam String roles,@RequestParam String name,@RequestParam String email) throws Exception {
		return dashboardService.getEffortExpenditureAnalysis(roles, name, email);
	}
	
	@GetMapping(value = "/gettotalEffortExpenditure")
	public ResponseEntity<?> gettotalEffortExpenditure(@RequestParam String roles,@RequestParam String name,@RequestParam String email) throws Exception {
		return dashboardService.gettotalEffortExpenditure(roles, name, email);
	}
	
	@GetMapping(value = "/gettopEffortsSpent")
	public ResponseEntity<?> gettopEffortsSpent(@RequestParam String roles,@RequestParam String name,@RequestParam String email) throws Exception {
		return dashboardService.gettopEffortsSpent(roles, name, email);
	}


	@GetMapping(value = "/getProjectsTasksProcessChanged")
	public HashMap<String,Integer> getProjectsTasksProcessChanged(@RequestParam String roles, @RequestParam String name, @RequestParam String email) throws Exception {
		return dashboardService.getProjectsTasksProcessChanged(roles,name,email);
	}
	
	@GetMapping(value = "/getPendingApprovals")
	public ResponseEntity<?> getPendingApprovals(@RequestParam String name, @RequestParam String roles, @RequestParam String email, @RequestParam String duration) throws Exception {
		return dashboardService.getPendingApprovals(name,roles,email,duration);
	}
	
	@GetMapping(value = "/getActivityStream")
	public ResponseEntity<?> getActivityStream(@RequestParam String name,@RequestParam String email, @RequestParam String roles,@RequestParam String duration) throws Exception {
		return dashboardService.getActivityStream(name, email, roles,duration);
	}
}
