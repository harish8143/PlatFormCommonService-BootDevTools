package com.epsoft.ezflow.program.ScreenGeneration.test;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.epsoft.ezflow.program.controller.ScreenGeneratorController;
import com.epsoft.ezflow.program.model.ScreenTable;
import com.epsoft.ezflow.program.repository.ScreenTableRepo;
import com.epsoft.ezflow.program.service.ScreenGeneratorService;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ScreenGenerationTest {

	@Mock
	private ScreenGeneratorService screenGeneratorService;
	@Mock
	ScreenTableRepo screenTableRepo;
	  @Mock
	  private Logger LOGGER;
	  
	  private List<Map<String, Object>> expectedResponse;
	@Mock
	ScreenTable screenTable;

	@InjectMocks
	private ScreenGeneratorController screenGeneratorController;

	@Test
	public void testGetProjectsByProjectId_exception() {
		// setup
		try {
			screenGeneratorController.getDashboardData();
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}

	@Test
	public void testGetKPIScreens_exception() {
		try {
			screenGeneratorController.getKPIScreens();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void testGetListOfScreenNames_exception() {
		try {
			screenGeneratorController.getListOfScreenNames();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void testGetTableData_Exception() {
		try {
			screenGeneratorController.get_table_data("org_tenant");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void testGetScreenColumns_Exception() {
		try {
			screenGeneratorController.getScreenColumns();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void testSaveScreenAndElementTabledata_Exception() {
		try {

//    			Mockito.when(screenTableRepo.save(screenTable)).thenReturn(null);
			screenGeneratorController.saveScreenAndElementTabledata(screenTable);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Test
    public void testGetAllOrgData_success() {
      try {
    	  String master_tenant = "8454bfg-dv687fds-76987";
        screenGeneratorController.getallOrgData(master_tenant);
    } catch (Exception e) {
      LOGGER.error("testGetAllOrgData_success:" + e);
      e.printStackTrace();
    }
    }  
 
	@Test
    public void testGetallOrgData_Exception() throws ClassNotFoundException, SQLException {
		String master_tenant = "8454bfg-dv687fds-76987";
      when(screenGeneratorService.getAllOrgData(master_tenant)).thenThrow(new RuntimeException("Test Exception"));
      List<Map> response = screenGeneratorController.getallOrgData(master_tenant);
      assertNotNull(response);
    }
}
