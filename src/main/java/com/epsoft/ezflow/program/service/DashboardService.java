package com.epsoft.ezflow.program.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.model.DashboardList;
import com.epsoft.ezflow.program.model.DashboardMetrics;
import com.epsoft.ezflow.program.model.DashboardMetricsWidgets;

public interface DashboardService {
		
	ResponseEntity<?> getAllProjectStatus(String roles, String name, String email) throws Exception;

	ResponseEntity<?> getProjectProgressByDuration(String duration, String roles, String name, String email) throws Exception;

	ResponseEntity<?> getProjectCompletionDuration(String duration, String roles, String name, String email) throws Exception;

	ResponseEntity<?> getUpcomingDueDates(String roles, String name, String email) throws Exception;

	ResponseEntity<?> getEffortExpenditureAnalysis(String roles, String name, String email) throws Exception;
	
	HashMap<String,Integer> getProjectsTasksProcessChanged(String roles, String name,String email) throws Exception;

	ResponseEntity<?> getPendingApprovals(String name, String roles,String email,String duration) throws Exception;

	ResponseEntity<?> getActivityStream(String name, String email, String roles,String duration) throws Exception;

	ResponseEntity<?> gettotalEffortExpenditure(String roles, String name, String email);

	ResponseEntity<?> getAllTaskStatus(String roles, String name, String email);

	ResponseEntity<?> getAllTasksProgressByDuration(String duration, String roles, String name, String email);

	ResponseEntity<?> gettopEffortsSpent(String roles, String name, String email);

	Map<String, Object> createDashboard(DashboardList dashboardList,String timezone);
	
	Map<String, Object> updateDashboard(DashboardList dashboardList,String timezone) throws Exception;
	
	Map<String, Object> fetchDashboardListByUser(String timezone) throws Exception;
	
	Map<String, Object> deleteDashboardById(Long id);
	
	Map<String, Object> fetchDashboardMetricsList() throws Exception;
	
	Map<String, Object> fetchDashboardWidgetsList() throws Exception;
	
	Map<String, Object> saveDashboardMetricsWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets, String timezone);

	Map<String, Object> fetchDashboardMetricsAndWidgetsValues(Long screenId);

	Map<String, Object> deleteDashboardMetricOrWidgetById(Long id);

	Map<String, Object> updateDashboardMetricsWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets,Long screenId, String timezone);
	
	Map<String, Object> updateNewDashboardMetricsWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets,Long screenId, String timezone);

	Map<String, Object> updateEachDashboardMetricsOrWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets,String timezone) throws Exception;

	Map<String, Object> fetchDashboardProjectWidgetValue(Long screenId);	
}
