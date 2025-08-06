package com.epsoft.ezflow.program.controller.test;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.DashboardController;
import com.epsoft.ezflow.program.controller.ProjectController;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.service.DashboardService;
import com.epsoft.ezflow.program.service.ProjectService;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class DashboardControllerTest {

	@InjectMocks
	private DashboardController dashboardController;

	@Mock
	private DashboardService dashboardService;

	@Test
	public void testFetchDashboardListByUserWithValidTimezoneHeader() throws Exception {
		String timezone = "Asia/Calcutta";
	    ResponseEntity<Map<String, Object>> response = dashboardController.fetchDashboardListByUser(timezone);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	}
	
	@Test
	public void testFetchDashboardListByUserWithInvalidTimezoneHeader() throws Exception {
	    String timezone = "Invalid/Timezone";
	    ResponseEntity<Map<String, Object>> response = dashboardController.fetchDashboardListByUser(timezone);
	    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
	}
	
	
	@Test
	public void testDeleteDashboard() {
		Long dashboardId = 1L;
		Map<String, Object> expectedResponse = new HashMap<>();
		expectedResponse.put("message", "Dashboard deleted successfully.");

		doReturn(expectedResponse).when(dashboardService).deleteDashboardById(dashboardId);
		ResponseEntity<Map<String, Object>> response = dashboardController.deleteDashboard(dashboardId);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(expectedResponse, response.getBody());
		System.out.println("The Supporting role of the Response in the dashBoard");
		verify(dashboardService).deleteDashboardById(dashboardId);
	}
	
	
	@Test
	public void testDeleteDashboardWithException() {
		Long dashboardId = 1L;
		
		Map<String, Object> expectedResponse = new HashMap<>();
		expectedResponse.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
		expectedResponse.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());

		doThrow(new RuntimeException()).when(dashboardService).deleteDashboardById(dashboardId);
		ResponseEntity<Map<String, Object>> response = dashboardController.deleteDashboard(dashboardId);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals(expectedResponse, response.getBody());
		verify(dashboardService).deleteDashboardById(dashboardId);
	}
	
	@Test
	  public void testFetchDashboardMetricsAndWidgetsValues() throws Exception {
	    Map<String, Object> expectedResponse = new HashMap<>();
	    expectedResponse.put("key1", "value1");
	    expectedResponse.put("key2", "value2");
	    when(dashboardService.fetchDashboardMetricsAndWidgetsValues(anyLong())).thenReturn(expectedResponse);
	    ResponseEntity<Map<String, Object>> actualResponse = dashboardController.fetchDashboardMetricsAndWidgetsValues(123L);
	    assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
	    assertEquals(expectedResponse, actualResponse.getBody());
	  }
	
	@Test
	public void testDeleteDashboardMetricOrWidgetById() {
	
		Long id = 123L;
		Map<String, Object> expectedResponse = new HashMap<>();
		expectedResponse.put("message", "Successfully deleted metric or widget with id " + id);
		when(dashboardService.deleteDashboardMetricOrWidgetById(id)).thenReturn(expectedResponse);
		ResponseEntity<Map<String, Object>> actualResponse = dashboardController.deleteDashboardMetricOrWidgetById(id);
		assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
		assertEquals(expectedResponse, actualResponse.getBody());
		verify(dashboardService, times(1)).deleteDashboardMetricOrWidgetById(ArgumentMatchers.eq(id));
	}
}
