package com.epsoft.ezflow.program.repository;


import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.ScreenTable;


@Repository
public interface ScreenTableRepo extends JpaRepository<ScreenTable, Long> {

	@Query(value = "select * from \"ScreenTable\"", nativeQuery = true)
	public List<Map<String, Object>> getScreenColumns();

	@Query(value = "SELECT table_name FROM INFORMATION_SCHEMA.TABLES WHERE table_schema='28b22b35-9dc5-4860-b5b5-559855d9618c'", nativeQuery = true)
	public List<Object> getlistOfTablesFromDb();

//	@Query(value = "select \"Screen_ID\",\"Screen_Name\",\"Table_Name\" from \"ScreenTable\"", nativeQuery = true)
	@Query(value = "SELECT * FROM \"ScreenTable\"", nativeQuery = true)
	public List<Map<String, Object>> getListOfScreenNames();

	@Query(value = "select * from \"ElementTable\" where \"ScreenId\" =?1 ", nativeQuery = true)
	public List<Map<String, Object>> getTheListOfColumnsBasedOnTable(Integer screen_id);

	@Query(value = "SELECT column_name , data_type FROM information_schema.columns WHERE table_schema = '28b22b35-9dc5-4860-b5b5-559855d9618c'"
			+ "AND table_name   = ?1", nativeQuery = true)
	public List<Map<String, Object>> onselect_table_getFields(String tablename);

	@Query(value = "SELECT * FROM \"ElementTable\" WHERE \"ScreenId\" = ?1 ", nativeQuery = true)
	public List<Map<String, Object>> update_element_table_row(int screenId);

	@Query(value = "select C.COLUMN_NAME FROM  \r\n" + "INFORMATION_SCHEMA.TABLE_CONSTRAINTS T  \r\n"
			+ "JOIN INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE C  \r\n" + "ON C.CONSTRAINT_NAME=T.CONSTRAINT_NAME  \r\n"
			+ "WHERE  \r\n" + "C.TABLE_NAME=?1  \r\n" + "and T.CONSTRAINT_TYPE='PRIMARY KEY'", nativeQuery = true)
	public String getOnlyPrimaryKey(String tablename);

	@Query(value = "SELECT * FROM  \"ScreenTable\" WHERE \"ScreenType\" = ?1", nativeQuery = true)
	public List<ScreenTable> getScreenByScreenType(String screenType);

	@Query(value = "SELECT \"PortalName\" FROM \"KPI\"", nativeQuery = true)
	public List<Map<String, Object>> getKPIScreens();

	@Query(value = "SELECT * FROM \"dashboards\"", nativeQuery = true)
	public List<Map<String, Object>> getDashboardData();

//	@Query(value = "SELECT * FROM \"28b22b35-9dc5-4860-b5b5-559855d9618c\".\"org_tenant\"", nativeQuery = true)
//	public List<Map<String, Object>> getAllOrgData();
}