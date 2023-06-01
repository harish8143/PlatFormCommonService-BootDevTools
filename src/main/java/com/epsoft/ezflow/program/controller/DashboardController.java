package com.epsoft.ezflow.program.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.model.DashboardList;
import com.epsoft.ezflow.program.model.DashboardMetrics;
import com.epsoft.ezflow.program.model.DashboardMetricsWidgets;
import com.epsoft.ezflow.program.service.DashboardService;

@CrossOrigin
@Log4j2
@RestController
@RequestMapping("/platform-service/dashboard")
public class DashboardController {
	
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
	
	
	@PostMapping(value = "/createDashboard")
	public ResponseEntity<Map<String, Object>> createDashboard(@RequestBody DashboardList dashboardList,@RequestHeader("timezone") String timezone) {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.createDashboard(dashboardList,timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
		
	@PostMapping(value = "/updateDashboard")
	public ResponseEntity<Map<String, Object>> updateDashboard(@RequestBody DashboardList dashboardList,@RequestHeader("timezone") String timezone) throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.updateDashboard(dashboardList,timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/findDashboardListByUser")
	public ResponseEntity<Map<String, Object>> fetchDashboardListByUser(@RequestHeader("timezone") String timezone) throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.fetchDashboardListByUser(timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/deleteDashboard")
	public ResponseEntity<Map<String, Object>> deleteDashboard(@RequestParam("id") Long id) {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.deleteDashboardById(id);
		return new ResponseEntity<>(response, HttpStatus.OK);

	}
	
	
	@GetMapping(value = "/findDashboardMetricsList")
	public ResponseEntity<Map<String, Object>> fetchDashboardMetricsList() throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.fetchDashboardMetricsList();
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/findDashboardWidgetsList")
	public ResponseEntity<Map<String, Object>> fetchDashboardWidgetsList() throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.fetchDashboardWidgetsList();
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	} 
	
	
	@PostMapping(value = "/saveDashboardMetricsWidgets")
	public ResponseEntity<Map<String, Object>> saveDashboardMetricsWidgets(@RequestBody List<DashboardMetricsWidgets> dashboardMetricsWidgets,@RequestHeader("timezone") String timezone) {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.saveDashboardMetricsWidgets(dashboardMetricsWidgets,timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/findDashboardMetricsAndWidgetsValues")
	public ResponseEntity<Map<String, Object>> fetchDashboardMetricsAndWidgetsValues(@RequestParam("screenId") Long screenId) throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.fetchDashboardMetricsAndWidgetsValues(screenId);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/deleteDashboardMetricOrWidgetById")
	public ResponseEntity<Map<String, Object>> deleteDashboardMetricOrWidgetById(@RequestParam("id") Long id) {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.deleteDashboardMetricOrWidgetById(id);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
	@PostMapping(value = "/updateDashboardMetricsWidgets")
	public ResponseEntity<Map<String, Object>> updateDashboardMetricsWidgets(@RequestBody List<DashboardMetricsWidgets> dashboardMetricsWidgets,@RequestParam("screenId") Long screenId,@RequestHeader("timezone") String timezone) {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.updateDashboardMetricsWidgets(dashboardMetricsWidgets,screenId,timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	
	@PostMapping(value = "/updateNewDashboardMetricsWidgets")
	public ResponseEntity<Map<String, Object>> updateNewDashboardMetricsWidgets(@RequestBody List<DashboardMetricsWidgets> dashboardMetricsWidgets,@RequestParam("screenId") Long screenId,@RequestHeader("timezone") String timezone) {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.updateNewDashboardMetricsWidgets(dashboardMetricsWidgets,screenId,timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@PostMapping(value = "/updateEachDashboardMetricOrWidget")
	public ResponseEntity<Map<String, Object>> updateEachDashboardMetricsOrWidgets(@RequestBody List<DashboardMetricsWidgets> dashboardMetricsWidgets,@RequestHeader("timezone") String timezone) throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.updateEachDashboardMetricsOrWidgets(dashboardMetricsWidgets,timezone);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/findDashboardProjectWidgetValue")
	public ResponseEntity<Map<String, Object>> fetchDashboardProjectWidgetValue(@RequestParam("screenId") Long screenId) throws Exception {
		Map<String, Object> response = new HashMap<>();
		response = dashboardService.fetchDashboardProjectWidgetValue(screenId);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
}
