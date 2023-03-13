package com.epsoft.ezflow.program.repository;


import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;

import com.epsoft.ezflow.program.model.ScreenTable;


@Repository
public interface ScreenTableRepo extends JpaRepository<ScreenTable, Long> {

	@Query(value = "select * from \"ScreenTable\"", nativeQuery = true)
	public List<Map<String, Object>> getScreenColumns();

//	@Query(value = "SELECT table_name FROM INFORMATION_SCHEMA.TABLES WHERE table_schema = ?1", nativeQuery = true)
	@Query(value = "SELECT table_name FROM INFORMATION_SCHEMA.TABLES WHERE table_schema = ?1 OR table_schema = 'public'", nativeQuery = true)
	public List<Object> getlistOfTablesFromDb(String tenantId);

//	@Query(value = "select \"Screen_ID\",\"Screen_Name\",\"Table_Name\" from \"ScreenTable\"", nativeQuery = true)
	@Query(value = "SELECT * FROM \"ScreenTable\"", nativeQuery = true)
	public List<Map<String, Object>> getListOfScreenNames();

	@Query(value = "select * from \"ElementTable\" where \"ScreenId\" =?1 ", nativeQuery = true)
	public List<Map<String, Object>> getTheListOfColumnsBasedOnTable(Integer screen_id);

	@Query(value = "SELECT column_name , data_type FROM information_schema.columns WHERE (table_schema = ?1 OR table_schema = 'public') AND table_name = ?2", nativeQuery = true)
	public List<Map<String, Object>> onselect_table_getFields(String tenantId,String tablename);

	@Query(value = "SELECT * FROM \"ElementTable\" WHERE \"ScreenId\" = ?1 ", nativeQuery = true)
	public List<Map<String, Object>> update_element_table_row(int screenId);

//	@Query(value = "select C.COLUMN_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS T JOIN INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE C ON C.CONSTRAINT_NAME=T.CONSTRAINT_NAME WHERE C.TABLE_NAME=?1 and T.CONSTRAINT_TYPE='PRIMARY KEY'", nativeQuery = true)
//	public String getOnlyPrimaryKey(String tablename);

	@Query(value = "SELECT * FROM  \"ScreenTable\" WHERE \"ScreenType\" = ?1", nativeQuery = true)
	public List<ScreenTable> getScreenByScreenType(String screenType);

	@Query(value = "SELECT \"PortalName\" FROM \"KPI\"", nativeQuery = true)
	public List<Map<String, Object>> getKPIScreens();

	@Query(value = "SELECT * FROM \"dashboards\"", nativeQuery = true)
	public List<Map<String, Object>> getDashboardData();
	
//	@Query(value = "SELECT column_name FROM information_schema.constraint_column_usage WHERE table_schema = ?1 AND table_name = ?2 AND constraint_name LIKE '%_pkey'", nativeQuery = true )
	@Query(value = "SELECT column_name FROM information_schema.constraint_column_usage WHERE (table_schema = ?1 OR table_schema = 'public') AND table_name = ?2 AND constraint_name LIKE '%_pkey'",  nativeQuery = true )
	public String getPrimarykeyColumnName(String tenantId,String tablename);

//	@Query(value = "SELECT * FROM \"28b22b35-9dc5-4860-b5b5-559855d9618c\".\"org_tenant\"", nativeQuery = true)
//	public List<Map<String, Object>> getAllOrgData();
}