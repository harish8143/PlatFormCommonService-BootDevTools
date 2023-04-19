package com.epsoft.ezflow.program.service;




import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;

import com.epsoft.ezflow.program.model.RequestPayLoad;
import com.epsoft.ezflow.program.model.ScreenTable;

//import com.aiotal.registration.userregistration.beans.RequestPayLoad;



public interface ScreenGeneratorService {

	public List<Map<String, Object>> getScreenColumns();

	public Object getListOfTablesFromDB();

	public List<Map<String, Object>> getListOfScreenNames();

	public Map<String, Object> deleteDataInTable(String table_name, String column_name, String row_id,String tenantId)
			throws ClassNotFoundException, SQLException;

	public List<Map> get_table_data(String tablename,String tenantId) throws ClassNotFoundException, SQLException;

	// update table data
	public Map<String, Object> update_table_row(String tablename, String fieldname, String id, RequestPayLoad requesentity,String tenantId,String updatedBy)
			throws ClassNotFoundException, SQLException;

	// save
	public String saveTableData(String tablename, RequestPayLoad requesentity,String tenantId,String createdBy)
			throws ClassNotFoundException, SQLException;

	public List<Map<String, Object>> getTheListOfColumnsBasedOnTable(@PathVariable("screen_id") Integer screen_id);

	public List<Map<String, Object>> get_table_fields(String tablename);

	public ScreenTable savescreendata(ScreenTable ScreenTable);

	public ScreenTable updateScreenTableData(long id, ScreenTable requesentity) throws ClassNotFoundException, SQLException;

	public String updateScreenTableDataOld(int id, RequestPayLoad requesentity,String tenantId)
			throws ClassNotFoundException, SQLException;

	public List<Map> saveScreenAndElementTabledata(ScreenTable ScreenTable,String tenantId) throws ClassNotFoundException, SQLException;

	public List<Map<String, Object>> update_element_table_row(int id, int screenId, RequestPayLoad requesentity,String tenantId)
			throws ClassNotFoundException, SQLException;

	public void deleteDataInScreenTableAndElementTable(Integer Screen_ID,String tenantId) throws ClassNotFoundException, SQLException;

	public List<Map> getUpdatedFieldsDataFromElementTable(long screenId,String tenantId) throws ClassNotFoundException, SQLException;

	public List<Map> getTableDataByCondition(String tablename, long screenId,String tenantId)
			throws ClassNotFoundException, SQLException;

	public List<ScreenTable> getScreenByScreenType(String screenType);
	
	public List<Map> getAllOrgData() throws ClassNotFoundException, SQLException;
	
	public List<Map<String, Object>> getKPIScreens();

	public List<Map<String, Object>> getDashboardData();

	public boolean checkBotName(String tenantId, String tenant_name, String master_tenant);

	public boolean checkScreenName(String tenantId, String Screen_Name);



	

}
