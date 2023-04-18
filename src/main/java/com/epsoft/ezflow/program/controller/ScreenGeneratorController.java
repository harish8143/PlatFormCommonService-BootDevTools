package com.epsoft.ezflow.program.controller;

import static org.mockito.ArgumentMatchers.nullable;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.model.RequestPayLoad;
import com.epsoft.ezflow.program.model.ScreenTable;
import com.epsoft.ezflow.program.service.ScreenGeneratorService;



@CrossOrigin
@RestController
@RequestMapping("/platform-service/screenGenerator")
public class ScreenGeneratorController {
	
	public static Logger LOGGER = LogManager.getLogger(ScreenGeneratorController.class);
	
	@Autowired
	ScreenGeneratorService screenGeneratorService;

	// save screen table data
	@PostMapping("/saveScreenTableData")
	public ScreenTable savescreendata(@RequestBody ScreenTable screenTable) {
		return screenGeneratorService.savescreendata(screenTable);
	}

	// screenName and TableName in admin screen
	@GetMapping("/getScreenColumns")
	public ResponseEntity<?> getScreenColumns() {
		List<Map<String, Object>> data = screenGeneratorService.getScreenColumns();
		return ResponseEntity.ok(data);
	}

	// list of existing tables in admin
	@GetMapping("/tables")
	public Object getListOfTables() {
		return screenGeneratorService.getListOfTablesFromDB();
	}

	// get all screens in user screen
	@GetMapping("/get-list-of-screennames")
	public ResponseEntity<?> getListOfScreenNames() {
		List<Map<String, Object>> data = screenGeneratorService.getListOfScreenNames();
		return ResponseEntity.ok(data);
	}

	// 2.delete row in user screen
	
	@DeleteMapping("/delete-data-in-table/{table_name}/{column_name}/{row_id}")
	public ResponseEntity<Map<String, Object>> deleteDataInTable(@PathVariable("table_name") String table_name,
			@PathVariable("column_name") String column_name, @PathVariable("row_id") String row_id)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		Map<String, Object> response = new HashMap<>();
		response = screenGeneratorService.deleteDataInTable(table_name, column_name, row_id, tenantId);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	// 3.get the table data based on screen name in user screen
	@GetMapping("/getdataby/{tablename}")
	public List<Map> get_table_data(@PathVariable String tablename) throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		List<Map> data = screenGeneratorService.get_table_data(tablename, tenantId);
		return data;
	}

	// 3. update quarry_ update table row in user screen
	@PutMapping("/update_table_row/{tablename}/{fieldname}/{rowid}")
	public ResponseEntity<Map<String, Object>> update_table_row(@PathVariable("tablename") String tablename,
			@PathVariable("fieldname") String fieldname, @PathVariable("rowid") String id,
			@RequestBody RequestPayLoad requesentity) throws ClassNotFoundException, SQLException {
		Map<String, Object> response = new HashMap<>();
		String tenantId = Utils.getTenantId();
		String updatedBy = Utils.getUserName();
		response = screenGeneratorService.update_table_row(tablename, fieldname, id, requesentity, tenantId,
				updatedBy);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	// save new rows in table in user screen
	@PostMapping("/savetabledata/{tablename}")
	public String saveNewtabledata(@PathVariable("tablename") String tablename,
			@RequestBody RequestPayLoad requesentity) throws ClassNotFoundException, SQLException {
		
		String tenantId = Utils.getTenantId();
		String createdBy = Utils.getUserIdFromContext();
		return screenGeneratorService.saveTableData(tablename, requesentity, tenantId, createdBy);
	}

	// get list of columns from element table based on screen id in user screen
	@GetMapping("/get-list-of-columns/{screen_id}")
	public ResponseEntity<?> getTheListOfColumnsBasedOnTable(@PathVariable("screen_id") Integer screen_id) {
		List<Map<String, Object>> data = screenGeneratorService.getTheListOfColumnsBasedOnTable(screen_id);
		return ResponseEntity.ok(data);
	}

	// get tables fields and data type based on table name in user screen
	@GetMapping("/gettablefields/{tablename}")
	public ResponseEntity<?> on_select_table_getFields(@PathVariable String tablename) {
		List<Map<String, Object>> data = screenGeneratorService.get_table_fields(tablename);
		return ResponseEntity.ok(data);
	}

	// update ScreenTable in admin screen
	@PutMapping("/update-screen-tabledata/{rowid}")
	public ScreenTable updateScreenTableData(@PathVariable("rowid") long id, @RequestBody ScreenTable screenTable)
			throws ClassNotFoundException, SQLException {

		ScreenTable data = screenGeneratorService.updateScreenTableData(id, screenTable);

		return data;
	}

	// update ScreenTable in admin screen with jdbc
	@PutMapping("/update-screen-tabledataOld/{rowid}")
	public String updateScreenTableDataOld(@PathVariable("rowid") int id, @RequestBody RequestPayLoad requesentity)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		String data = screenGeneratorService.updateScreenTableDataOld(id, requesentity, tenantId);

		return data;
	}

	@PostMapping("/save/screen-elementTabledata")
	public ResponseEntity<?> saveScreenAndElementTabledata(@RequestBody ScreenTable screenTable)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();

		List<Map> data = screenGeneratorService.saveScreenAndElementTabledata(screenTable, tenantId);
		return ResponseEntity.ok(data);

	}

	// update the element table row based on the element id

	@PutMapping("/update-elementTable-row/{elementId}/{screenId}")
	public List<Map<String, Object>> update_element_table_row(@PathVariable("elementId") int elementId,
			@PathVariable("screenId") int screenId, @RequestBody RequestPayLoad requesentity)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		List<Map<String, Object>> data = screenGeneratorService.update_element_table_row(elementId, screenId,
				requesentity, tenantId);

		return data;
	}

	// Delete API for delete the screen in ScreenTable and Element table
	@DeleteMapping("/delete-data-in-screen-and-element-table/{Screen_ID}")
	public void deleteDataInScreenTableAndElementTable(@PathVariable("Screen_ID") Integer Screen_ID)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		screenGeneratorService.deleteDataInScreenTableAndElementTable(Screen_ID, tenantId);
	}

	// get the updated fields from Element table
	@GetMapping("/getElement-FieldsData/{screenId}")
	public List<Map> getUpdatedFieldsDataFromElementTable(@PathVariable("screenId") long screenId)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		List<Map> data = screenGeneratorService.getUpdatedFieldsDataFromElementTable(screenId, tenantId);

		return data;
	}

	// get the table column based on the show grid is true
	@GetMapping("/getdatabytable/{tablename}/{screenId}")
	public List<Map> getTableDataByCondition(@PathVariable String tablename, @PathVariable long screenId)
			throws ClassNotFoundException, SQLException {
		String tenantId = Utils.getTenantId();
		List<Map> data = screenGeneratorService.getTableDataByCondition(tablename, screenId, tenantId);
		return data;
	}

	// get list of screen by screenType

	@GetMapping("/getscreens/{screenType}")
	public List<ScreenTable> getScreenByScreenType(@PathVariable("screenType") String screenType) {
		List<ScreenTable> data = screenGeneratorService.getScreenByScreenType(screenType);
		return data;
	}

	@GetMapping("/get-kpi-screens")
	public ResponseEntity<?> getKPIScreens() {
		List<Map<String, Object>> data = screenGeneratorService.getKPIScreens();
		return ResponseEntity.ok(data);
	}

	@GetMapping("/get-dashboard-data")
	public ResponseEntity<?> getDashboardData() {
		List<Map<String, Object>> data = screenGeneratorService.getDashboardData();
		return ResponseEntity.ok(data);
	}

	@GetMapping("/get-allorgtenent-data")	
	public List<Map> getallOrgData() {
		LOGGER.debug("start of getAllOrgTenent-table");
		List<Map> response = null;
		try {
		    response = screenGeneratorService.getAllOrgData();
			LOGGER.info("ORG Table response : " + response);
			LOGGER.debug("End of ORG Table response");
		} catch (Exception e) {
			LOGGER.error("Exception occured while fetching data" + e.getMessage());
			LOGGER.debug("response" + e.getMessage());
		}
		 return response;
	}
	
	@PostMapping(value = "/check-tenant/{master_tenant}")
	public ResponseEntity<Object> checktenantName(@RequestParam String tenant_name, @PathVariable("master_tenant") String master_tenant) throws SQLException {

		LOGGER.debug("Start of saveBot method");
		String tenantId = Utils.getTenantId();
		try {
			boolean response = screenGeneratorService.checkBotName(tenantId, tenant_name,master_tenant);
			LOGGER.info("Check bot response : " + response);

			return new ResponseEntity<Object>(response, HttpStatus.OK);
		} catch (Exception e) {

			if (e instanceof SQLException) {
				LOGGER.error("Exception occured while fetching data  with error code {} " + e);
				throw new SQLException(e.getMessage());
			}

			else {
				LOGGER.error("Exception occured while fetching the tenant_name with error code DATA_NOT_FOUND.getErrorCode()");
			}
		}
		return null;
	}
	
	@PostMapping(value = "/check-ScreenName")
	public ResponseEntity<Object> checkScreenName(@RequestParam String Screen_Name) throws SQLException {

		LOGGER.debug("Start of saveBot method");
		String tenantId = Utils.getTenantId();
		try {
			boolean response = screenGeneratorService.checkScreenName(tenantId, Screen_Name);
			LOGGER.info("Check Screen response : " + response);

			return new ResponseEntity<Object>(response, HttpStatus.OK);
		} catch (Exception e) {

			if (e instanceof SQLException) {
				LOGGER.error("Exception occured while fetching data  with error code {} " + e);
				throw new SQLException(e.getMessage());
			}

			else {
				LOGGER.error("Exception occured while fetching the ScreenName with error code DATA_NOT_FOUND.getErrorCode()");
			}
		}
		return null;
	}
}



