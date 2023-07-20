package com.epsoft.ezflow.program.service.impl;

import static org.mockito.ArgumentMatchers.intThat;
import static org.mockito.ArgumentMatchers.nullable;

import java.io.File;
import java.io.IOException;

//public class ScreenGeneratorServiceImpl {
//
//}

//package com.aiotal.registration.userregistration.services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bouncycastle.math.ec.custom.sec.SecT113Field;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.RequestPayLoad;
import com.epsoft.ezflow.program.model.ScreenTable;
import com.epsoft.ezflow.program.model.UserCategory;
import com.epsoft.ezflow.program.repository.ScreenTableRepo;
import com.epsoft.ezflow.program.service.ScreenGeneratorService;
import com.epsoft.ezflow.program.utils.AESUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ScreenGeneratorServiceImpl implements ScreenGeneratorService {

	public static Logger LOGGER = LogManager.getLogger(ScreenGeneratorServiceImpl.class);
	
	@Value("${environment}")
	String environment;

	@Value("${envusername}")
	String envusername;

	@Value("${envpassword}")
	String envpassword;
	
	@Value("${asimovDB}")
	String asimovDB;

	@Value("${envdb}")
	String envdb;

	@Autowired
	ScreenTableRepo screenTableRepo;

	
//	DbConnection dbConnection = new DbConnection();
	
	public Connection getConnection() throws ClassNotFoundException, SQLException {
		 Class.forName("org.postgresql.Driver");
		 System.out.println(environment+""+envusername+""+envpassword+""+asimovDB);
		 Connection connection = DriverManager.getConnection("jdbc:postgresql://"+environment+"/"+asimovDB+"?ApplicationName=PCS", envusername,envpassword);
		 log.info("Connection Established successfully");
		 return connection;
		}

	
	public HikariDataSource getDatasoureConfig(String tenantID) {
		 HikariDataSource ds = new HikariDataSource();
		 // ds.setPoolName("Services New" + new Date().getTime());
		 ds.setIdleTimeout(6000);
		 ds.setMaxLifetime(60000);
		 ds.setMinimumIdle(0);
		 ds.setMaximumPoolSize(5);
		 ds.setUsername(envusername);
		 ds.setPassword(envpassword);
//		 String environment="pgpooldev:5430";
//		 String envdb="eiap_dev";
		 String url = "jdbc:postgresql://" + environment + "/" + asimovDB + "?currentSchema=" + tenantID+"&ApplicationName=PCS";
		 ds.setJdbcUrl(url);
		 ds.setSchema(tenantID);
		 ds.setDriverClassName("org.postgresql.Driver");

		 return ds;
	 }
	
	
	@Override
	public List<Map<String, Object>> getScreenColumns() {
		return screenTableRepo.getScreenColumns();
	}

	@Override
	public Object getListOfTablesFromDB() {
		String tenantId = Utils.getTenantId();
		return screenTableRepo.getlistOfTablesFromDb(tenantId);
	}

	@Override
	public List<Map<String, Object>> getListOfScreenNames() {
		return screenTableRepo.getListOfScreenNames();
	}


	@Override
	public Map<String, Object> deleteDataInTable(String table_name, String column_name, String row_id, String tenantId)
			throws ClassNotFoundException, SQLException {
		String tableName = table_name;
		String columnTable = column_name;
		String rowId = row_id;
		Map<String, Object> response = new HashMap<>();
		String DefaultTenantName = "Production";
		if(table_name.contentEquals("client_environment")){
			String masterTenantQuery = "SELECT tenant_name FROM public.client_environment WHERE delete_status = false AND id = '" + row_id + "';";
			Connection connection = getConnection();
			Statement stmt = connection.createStatement();

			ResultSet rs1 = stmt.executeQuery(masterTenantQuery);
			String Tenantname = null;
			if (rs1.next()) {
				Tenantname = rs1.getString("tenant_name");
			}if(DefaultTenantName.equals(Tenantname)) {
				response.put("Code",ProgramErrorCodes.MASTERTENANTDELETE_FAILURE.getErrorCode());
				response.put("message",ProgramErrorCodes.MASTERTENANTDELETE_FAILURE.getErrorMsg());
			    return response;
			}
			String sql = "UPDATE public.client_environment SET delete_status = true WHERE "
			+ "\"" + columnTable + "\"" +" ='"+rowId+"'";
			log.info(sql);
			Connection con = getConnection();
			Statement st = con.createStatement();
			int rs = st.executeUpdate(sql);	
			log.info("Data  deleted from public client_env table");
			 response.put("Code",ProgramErrorCodes.TENANTDELETED_SUCCESS.getErrorCode());
			 response.put("message",ProgramErrorCodes.TENANTDELETED_SUCCESS.getErrorMsg());
			 return response;
		}else {
			String schema = "SELECT table_schema FROM information_schema.tables WHERE table_name = '" + table_name + "' AND (table_schema = 'public' OR table_schema = '"+tenantId+"');";
	        try (Connection con = getConnection();
	             Statement st = con.createStatement();
	             ResultSet rs = st.executeQuery(schema)) {
	            String schemaName = null;
	       
	            if (rs.next()) {
	                schemaName = rs.getString("table_schema");
	            }
	            String query = "";
	            if(schemaName.equals("public")) {
	            query = ("Delete FROM public." + "\""  + tableName + "\"" + " where " + "\"" + columnTable
	     					+ "\"" + " ='"+rowId+"';");	
	            }else {
			    query = ("Delete FROM \"" + tenantId + "\"." + "\"" + tableName + "\"" + " where " + "\"" + columnTable
					+ "\"" + " ='"+rowId+"';");
			    }
			log.info(query);
			Connection con1 = getConnection();
			Statement st1 = con1.createStatement();
			int rs1 = st1.executeUpdate(query);
			st1.close();
			con1.close();
			st.close();
			con.close();
			log.info("data deleted from given table :" +tableName);
			}
		  response.put("Code", ProgramErrorCodes.FIELDSDELETED_SUCCESS.getErrorCode());
		  response.put("message", ProgramErrorCodes.FIELDSDELETED_SUCCESS.getErrorMsg());
		}
		return response;
			
	}

	@Override
	public List<Map> get_table_data(String tableName, String tenantId) throws ClassNotFoundException, SQLException {
		List<Map> list1 = new LinkedList<Map>();

		String query = ("SELECT * FROM \"" + tenantId + "\"." + "\"" + tableName + "\"");
		Connection con = getConnection();
		Statement st = con.createStatement();
		ResultSet rs = st.executeQuery(query);
		ResultSetMetaData rsmd = rs.getMetaData();
		int columnsNumber = rsmd.getColumnCount();
		while (rs.next()) {
			Map obj = new LinkedHashMap();

			for (int i = 1; i <= columnsNumber; i++) {
				String columnValue = rs.getString(i);
				obj.put(rsmd.getColumnName(i), columnValue);
			}
			list1.add(obj);
		}
		st.close();
		con.close();
		return list1;

	}

	@Override
	public Map<String, Object> update_table_row(String tablename, String fieldname, String id, RequestPayLoad requesentity,
			String tenantId, String updateddBy) throws ClassNotFoundException, SQLException {

		String Quarry1 = "UPDATE \"" + tenantId + "\"." + "\"" + tablename + "\"" + " SET";
		String Quarry3 = "UPDATE public."+tablename+" SET";
		String column_values = "  ";
		String DefaultTenantName = "Production";
		Map<String, Object> response = new HashMap<>();
		List<LinkedHashMap<String, Object>> list = requesentity.getObjects();
		for (int i = 0; i < list.size(); i++) {
			LinkedHashMap<String, Object> linked_hashMap = list.get(i);
			int first_column = 1;
			for (Map.Entry<String, Object> entry : linked_hashMap.entrySet()) {

				if (first_column > 1) {
					String key_value = "\"" + entry.getKey() + "\"" + " = " + '\'' + entry.getValue() + '\'';
					column_values = column_values + ", " + key_value;
				} else {
					String key_value = "\"" + entry.getKey() + "\"" + " = " + '\'' + entry.getValue() + '\'';
					column_values = column_values + key_value;
				}

				first_column += 1;

			}
		}
		
		if (tablename.contentEquals("client_environment")) {
//			String updateClientenv = ("UPDATE public.client_environment SET" + column_values + " WHERE tenant_id IN "+
//					"(SELECT tenant_id FROM \"" + tenantId + "\"." + "\"" + tablename + "\"" + " where " + "\""
//					+ fieldname + "\"" +" ='"+id+"'"+" )");
//			Connection con = getConnection();
//			Statement st = con.createStatement();
//			int rs1 = st.executeUpdate(updateClientenv);
			String masterTenantQuery = "SELECT tenant_name FROM public.client_environment WHERE delete_status = false AND id = '" + id + "';";
			Connection connection = getConnection();
			Statement stmt = connection.createStatement();

			ResultSet rs1 = stmt.executeQuery(masterTenantQuery);
			String Tenantname = null;
			if (rs1.next()) {
				Tenantname = rs1.getString("tenant_name");
				System.out.println(Tenantname);
			}if(DefaultTenantName.equals(Tenantname)) {
			    response.put("Code", ProgramErrorCodes.MASTERTENANTUPDATE_FAILURE.getErrorCode());
			    response.put("message", ProgramErrorCodes.MASTERTENANTUPDATE_FAILURE.getErrorMsg());
			    return response;
			}
			String updated_ts = LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")).toString();
			String  Quarry2 = "UPDATE public.client_environment SET";
			String query = (Quarry2 + column_values + ", updated_by= '"+ updateddBy +"' ,updated_ts= '"+ updated_ts +"'  WHERE " + "\"" + fieldname + "\"" + " = '" + id+"'");
			Connection con = getConnection();
			Statement st = con.createStatement();
			int rs2 = st.executeUpdate(query);
			String result = null;
			log.info("data updated in client_env tadle");
			if(rs2>0) {
				response.put("Code",ProgramErrorCodes.FIELDSUPDATED_SUCCESS.getErrorCode());
				response.put("message",ProgramErrorCodes.FIELDSUPDATED_SUCCESS.getErrorMsg());
				 result = "Fields Updated Successfully";
			}else {
				result = "Data Not updated Successfully";
				response.put("Code", ProgramErrorCodes.FIELDSUPDATED_FAILURE.getErrorCode());
				response.put("message", ProgramErrorCodes.FIELDSUPDATED_FAILURE.getErrorMsg());
				log.info("Data Not updated Successfully ");
				log.info("data not updated in client_env tadle && table not contain org_tenant");
				throw new NullPointerException("Data Not Found");
			}
			st.close();
			con.close();
			return response;
			
		}else {
			String schema = "SELECT table_schema FROM information_schema.tables WHERE table_name = '" + tablename + "' AND (table_schema = 'public' OR table_schema = '"+tenantId+"');";
	        try (Connection con = getConnection();
	             Statement st = con.createStatement();
	             ResultSet rs = st.executeQuery(schema)) {

	            String schemaName = null;
	            

	            if (rs.next()) {
	                schemaName = rs.getString("table_schema");
	                System.out.println(schemaName);
	            }
	            String query = null;
	         if(schemaName.contains("public")){
	           query = (Quarry3 + column_values + " WHERE " + "\"" + fieldname + "\"" + " = '" + id+"'"); 
	        } else {
	           query = (Quarry1 + column_values + " WHERE " + "\"" + fieldname + "\"" + " = '" + id+"'");
	        }
			System.out.println(query);
			Connection con1 = getConnection();
			Statement st1 = con.createStatement();
			int rs1 = st.executeUpdate(query);
			String result = null;
			if (rs1 > 0) {
				result = "Fields Updated Successfully";
				response.put("Code",ProgramErrorCodes.FIELDSUPDATED_SUCCESS.getErrorCode());
				response.put("message",ProgramErrorCodes.FIELDSUPDATED_SUCCESS.getErrorMsg());
			} else {
				result = "Data Not updated Successfully";
				response.put("Code", ProgramErrorCodes.FIELDSUPDATED_FAILURE.getErrorCode());
				response.put("message", ProgramErrorCodes.FIELDSUPDATED_FAILURE.getErrorMsg());
				log.info("Data Not updated Successfully ");
				throw new NullPointerException("Data Not Found");
			}
			st.close();
			con.close();
			return response;
		}}
		
	}

	@Override
	public String saveTableData(String tablename, RequestPayLoad requesentity, String tenantId, String createdBy)
			throws ClassNotFoundException, SQLException {
		String TableName = tablename;
		String result = "Something went wrong";
		List<LinkedHashMap<String, Object>> list = requesentity.getObjects();
		for (int i = 0; i < list.size(); i++) {
			LinkedHashMap<String, Object> linked_hashMap = list.get(i);
			int first_column = 1;
			String cols = "(";
			String values = "(";
			for (Map.Entry<String, Object> entry : linked_hashMap.entrySet()) {

				if (first_column > 1) {
					cols = cols + " , " + "\"" + entry.getKey() + "\"";
					values = values + " , " + '\'' + entry.getValue() + '\'';

				} else {
					cols = cols + "\"" + entry.getKey() + "\"" + " ";
					values = values + '\'' + entry.getValue() + '\'';

				}
				first_column += 1;

			}

			String resultCols = cols + " )";
			String resultValus = values + " )";
			/*
			 * Create the schema into org_tenant table
			 */
			if (TableName.contentEquals("client_environment")) {
				
				String Querry1 = ("INSERT INTO public.client_environment" + " " + resultCols
						+ " VALUES " + resultValus + " RETURNING *");
				log.info(Querry1);
				Connection con1 = getConnection();
				Statement st = con1.createStatement();
				ResultSet resultSet1 = st.executeQuery(Querry1);
				ResultSetMetaData metaData2 = resultSet1.getMetaData();
				int col = metaData2.getColumnCount();
				List<Object> lists1 = new LinkedList<>();
				while (resultSet1.next()) {
					for (int s = 1; s <= col; s++) {
						String colunName1 = resultSet1.getString(s);
						lists1.add(colunName1);
					}
				}
				
				
				String id1 = lists1.get(0).toString();
				UUID schemaId = UUID.randomUUID();
				log.info("Tenant Id is:" + schemaId.toString());
				if (schemaId.toString() != null) {

					String tenantstring = schemaId.toString();

					try {
						Resource resource = new ClassPathResource("/data.sql");
						File file = new File("tmp.sql");
						FileUtils.copyInputStreamToFile(resource.getInputStream(), file);
						String content = FileUtils.readFileToString(file, "UTF-8");
						content = content.replaceAll("##SCHEMA_NAME##", '"' + tenantstring + '"');
						content = content.replaceAll("bottenantid", tenantstring);
						String absolutePath = file.getAbsolutePath();
						File tempFile = new File(absolutePath.replaceAll("tmp.sql", tenantstring + ".sql"));
						FileUtils.writeStringToFile(tempFile, content, "UTF-8");
					} catch (IOException e) {
						throw new RuntimeException("Generating file failed", e);
					}

					ResourceDatabasePopulator populator = null;
					if ("true" != null && "true".contains("true")) {
						populator = new ResourceDatabasePopulator(new FileSystemResource(tenantstring + ".sql"));
					} else {
						populator = new ResourceDatabasePopulator(
								new FileSystemResource("/workspace/" + tenantstring + ".sql"));
					}

					DatabasePopulatorUtils.execute(populator, getDatasoureConfig(tenantstring));
					log.info("Successfully Created Schema And Tables");
					
					
					HikariConfig dbConfig = new HikariConfig();
					String envusername1 = envusername;
					String envpassword1 = envpassword;
					String environment1 = environment;
					String asimovDB1 = asimovDB;
					String jdbcurl = "jdbc:postgresql://" + environment + "/" + asimovDB + "?currentSchema=public&ApplicationName=PCS";
					dbConfig.setJdbcUrl(jdbcurl);
					dbConfig.setUsername(envusername);
					dbConfig.setPassword(envpassword);
					dbConfig.setDriverClassName("org.postgresql.Driver");
					dbConfig.setIdleTimeout(6000);
					dbConfig.setMaxLifetime(60000);
					dbConfig.setMinimumIdle(0);
					dbConfig.setMaximumPoolSize(1);
					dbConfig.setConnectionTimeout(30000);
					HikariDataSource ds1 = new HikariDataSource(dbConfig);
					HikariDataSource ds = getDatasoureConfig(tenantstring);
					try (Connection conn = ds1.getConnection()) {
						PreparedStatement stmt1 = conn.prepareStatement("select max(id) from public.tenant_master");
						ResultSet result2 = stmt1.executeQuery();
						Long id2 = 0L;
						while (result2.next()) {
							id2 = result2.getLong(1);
						}
						PreparedStatement stmt = conn.prepareStatement(
								"insert into public.tenant_master (active, password, schema, tenant_id, url, username,id) values (?, ?, ?, ?, ?, ?,?)");
						stmt.setBoolean(1, true);
						String encryptedPassword = AESUtil.encryptPassword(ds.getPassword(), "encryptionSecretKey");
						stmt.setString(2, encryptedPassword);
						stmt.setString(3, tenantstring);
						stmt.setString(4, tenantstring);
						stmt.setString(5, ds.getJdbcUrl());
						stmt.setString(6, ds.getUsername());
						stmt.setLong(7, id2 + 1L);
						stmt.executeUpdate();
						// conn.close();

						// -- Fixing '8' as default which is System Admin Role
//						stmt3.setInt(1, Integer.parseInt("8"));
                            			// -- We need to loop and set all System Admin Users by default. For now, we are
                            			// setting only logged in System Admin User. Workaround should be assigning
                            			// categories to other system admins manually if required.
//                        stmt3.setString(2, createdBy);
//						these loop is for executing 5 default Categories to systemAdmin in new tenant

						String masterTenant = Utils.getMasterTenant();
						if(masterTenant == null){
						   masterTenant = Utils.getTenantId();
						}
						try {
						    String systemAdminsQuery = "SELECT user_id FROM user_application_roles WHERE role_id IN (SELECT role_id FROM roles WHERE name='System Admin') AND tenant_id = '"
						            + masterTenant + "'";
						    JdbcTemplate jdbcTemplate = new JdbcTemplate();
						    jdbcTemplate.setDataSource(getDatasoureConfig());
						    List<String> adminsList = jdbcTemplate.queryForList(systemAdminsQuery, String.class);
						    
						    // Checking whether the admin list is empty or not
						    if (!adminsList.isEmpty()) {
						        log.info("SystemAdmins List to link newly created Department: " + adminsList);
						        PreparedStatement categotyQuery = conn.prepareStatement("INSERT INTO " + '"' + tenantstring + '"' +
						                ".user_category (category_id, user_id) VALUES (?, ?)");

						        for (String sysAdmin : adminsList) {
						            log.debug("Iterating through SystemAdmins list to link with newly created Department");

						            // Loop for categoryId from 1 to 5 and link with each admin from the adminsList
						            for (int categoryId = 1; categoryId <= 5; categoryId++) {
						                UserCategory userCategory = new UserCategory(categoryId, sysAdmin);
						                categotyQuery.setInt(1, categoryId);
						                categotyQuery.setString(2, sysAdmin);
						                categotyQuery.executeUpdate();
						            }
						        }						        
						        categotyQuery.close();
						        log.info("Successfully Linked All SystemAdmins with the default created Department");
						    }
						} catch (Exception e) {
						    log.error("Exception occurred while linking the default created Department with existing SystemAdmins: " + e.getMessage());
						}

						stmt1.close();
						stmt.close();
						conn.close();
					} catch (Exception e) {
						System.out.println("Schema Generation Failed: " + e.getMessage());
					}
					

				}
				
				if(TableName.contentEquals("client_environment")) {
					String masterTenantQuery = "SELECT master_tenant FROM public.client_environment WHERE tenant_id = '" + tenantId + "';";
					Connection connection = getConnection();
					Statement stmt = connection.createStatement();

					ResultSet rs = stmt.executeQuery(masterTenantQuery);
					String masterTenant = null;

					if (rs.next()) {
						masterTenant = rs.getString("master_tenant");
						System.out.println(masterTenant);
					}
					String Query2 = ("UPDATE  public.client_environment "+"	SET delete_status = false, created_by='"
							+ createdBy + "', created_ts='"
							+ (LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC"))).toString() + "',tenant_id ='"
							+ schemaId.toString() + "',master_tenant ='" + masterTenant + "'	WHERE id=" + id1 + "");
				
 				int rs1 = st.executeUpdate(Query2);
				if (rs1 > 0) {
					log.info("Inserted Succesfully");

				} else {
					log.info("Data Not Inserted Succesfully");
					throw new NullPointerException("Data Not Inserted Succesfully");
				}
				log.info("updated timestamp and created_by successfully to insert in client_env table.");
				}else {
					log.error("update timestamp and created by failed to insert in client_env table && table not contain org_tenant.");
				}
				
			}
			else{
				String schema = "SELECT table_schema FROM information_schema.tables WHERE table_name = '" + tablename + "' AND (table_schema = 'public' OR table_schema = '"+tenantId+"');";

		        try (Connection con = getConnection();
		             Statement st = con.createStatement();
		             ResultSet rs = st.executeQuery(schema)) {

		            String schemaName = null;
		            

		            if (rs.next()) {
		                schemaName = rs.getString("table_schema");
		                System.out.println(schemaName);
		            }
		            String Querry = null;
		            if(schemaName.equals("public")) {
				    	 Querry = ("INSERT INTO public. \"" + TableName + "\"" + " " + resultCols
				    			+ "VALUES" + resultValus + "RETURNING *");
				    	log.info(Querry);
				      }else {
				    	 Querry = ("INSERT INTO \"" + tenantId + "\"." + "\"" + TableName + "\"" + " " + resultCols
									+ " VALUES " + resultValus + " RETURNING *"); 
				    	  log.info(Querry);
				      }

			Connection con1 = getConnection();
			Statement st1 = con1.createStatement();
			ResultSet resultSet = st1.executeQuery(Querry);

			ResultSetMetaData metaData = resultSet.getMetaData();
			int column = metaData.getColumnCount();
			List<Object> lists = new LinkedList<>();
			while (resultSet.next()) {
				for (int s = 1; s <= column; s++) {
					String colunName = resultSet.getString(s);
					lists.add(colunName);
				}
			}
			result = "Inserted Succesfully";
			st1.close();
			con1.close();
		  }
			result = "Inserted Succesfully";
		}
		return result;
	}
		return result;
		
	}

	@Override
	public List<Map<String, Object>> getTheListOfColumnsBasedOnTable(@PathVariable("screen_id") Integer screen_id) {
		return screenTableRepo.getTheListOfColumnsBasedOnTable(screen_id);
	}

	@Override
	public List<Map<String, Object>> get_table_fields(String tablename) {
		String tenantId = Utils.getTenantId();
		List<Map<String, Object>> list = screenTableRepo.onselect_table_getFields(tenantId,tablename);

		return list;
	}

	@Override
	public ScreenTable savescreendata(ScreenTable ScreenTable) {
		return screenTableRepo.save(ScreenTable);
	}

//	update in Admin Screen data in ScreenTable
	@Override
	public ScreenTable updateScreenTableData(long id, ScreenTable requesentity) {
		ScreenTable ScreenTable = screenTableRepo.findById(id).get();
		ScreenTable.setScreenType(requesentity.getScreenType());
		ScreenTable.setScreen_Name(requesentity.getScreen_Name());

		ScreenTable.setTable_Name(requesentity.getTable_Name());

		ScreenTable.setAllow_Delete(requesentity.isAllow_Delete());

		ScreenTable.setAllow_Edit(requesentity.isAllow_Edit());

		ScreenTable.setAllow_Insert(requesentity.isAllow_Insert());

		ScreenTable.setDefault_Sort(requesentity.getDefault_Sort());

		ScreenTable.setDefault_Filter_Clause(requesentity.getDefault_Filter_Clause());

		ScreenTable.setFields(requesentity.getFields());

		ScreenTable.setFormType(requesentity.getFormType());

		ScreenTable.setInsights(requesentity.getInsights());

		ScreenTable.setPreferences(requesentity.getPreferences());

		ScreenTable.setRow_Count(requesentity.getRow_Count());

		ScreenTable.setShow_As_Child(requesentity.isShow_As_Child());

		ScreenTable.setStatus(requesentity.isStatus());
		ScreenTable result = screenTableRepo.save(ScreenTable);

		return result;

	}

	@Override
	public List<Map> saveScreenAndElementTabledata(ScreenTable ScreenTable, String tenantId)
			throws ClassNotFoundException, SQLException {

		ScreenTable screentable = screenTableRepo.save(ScreenTable);

		String tableName = screentable.getTable_Name();
		long Screen_ID = screentable.getScreen_ID();
		Connection con = getConnection();
		Statement st = con.createStatement();
//		System.out.println(tableName);
//		System.out.println(Screen_ID);

//   it returns only two columns field_name and data_type
		List<Map<String, Object>> list = screenTableRepo.onselect_table_getFields(tenantId,tableName);

//		System.out.println(list.size());
		Map map = new LinkedHashMap();

//System.out.println(ResponseEntity.ok(list));

//		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//		LocalDateTime now = LocalDateTime.now();
//		String createdtime = (dtf.format(now));
//		System.out.println(createdtime);

		TimeZone timeZone = TimeZone.getDefault();
		Calendar calendar = Calendar.getInstance(timeZone);
		DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String formattedDate = formatter.format(calendar.getTime());
		log.info(formattedDate);

		for (int k = 1; k < list.size(); k++) {

			Object fieldName = (list.get(k).values()).toArray()[0];
			Object dataType = (list.get(k).values()).toArray()[1];
			String Display_Name = ((String) fieldName).toUpperCase();
			String ScreenId = "ScreenId";
			String ColumnName = "ColumnName";
			String data_type = "data_type";
			String DisplayName = "DisplayName";
			String CreateDatetime = "CreateDatetime";
			String UpdateDatetime = "UpdateDatetime";
			String Placeholder = "Enter PlaceHolder";
			String placeholder = "placeholder";
			String Querry = ("INSERT INTO  \"" + tenantId + "\".\"ElementTable\"  (" + "\"" + ScreenId + "\"" + ","
					+ "\"" + ColumnName + "\"" + "," + "\"" + data_type + "\"" + " , " + "\"" + DisplayName + "\""
					+ " , " + "\"" + CreateDatetime + "\"" + " , " + "\"" + UpdateDatetime + "\"" + "," + "\"" + placeholder + "\"" + ")" + "VALUES ("
					+ '\'' + Screen_ID + '\'' + " , " + '\'' + fieldName + '\'' + " , " + '\'' + dataType + '\'' + " , "
					+ '\'' + Display_Name + '\'' + " ," + '\'' + formattedDate + '\'' + " ," + '\'' + formattedDate + '\'' + " , "
					+ '\'' + Placeholder + '\'' + ")");
			log.info(Querry);

			int rs = st.executeUpdate(Querry);

		}

// ... here return the field data based on the screen name
//		 get the data based on the screen id
		List<Map> list1 = new LinkedList<Map>();
		String ElementTable = "ElementTable";

		String query_togetDataFromElementTable = ("SELECT * FROM \"" + tenantId + "\"." + "\"" + ElementTable + "\""
				+ "WHERE " + "\"ScreenId\"" + "= " + Screen_ID);
//		Connection con = dbConnection.getConnection();
//		Statement st = con.createStatement();

		ResultSet rs = st.executeQuery(query_togetDataFromElementTable);
		ResultSetMetaData rsmd = rs.getMetaData();
		int columnsNumber = rsmd.getColumnCount();
		while (rs.next()) {
			Map obj = new LinkedHashMap();

			for (int i = 1; i <= columnsNumber; i++) {
				String columnValue = rs.getString(i);
				obj.put(rsmd.getColumnName(i), columnValue);
			}
			list1.add(obj);

		}
		st.close();
		con.close();
		return list1;

	}

	@Override
	public List<Map<String, Object>> update_element_table_row(int elementId, int screenId, RequestPayLoad requesentity,
			String tenantId) throws ClassNotFoundException, SQLException {
		String tablename = "ElementTable";
		String Quarry1 = "UPDATE \"" + tenantId + "\"." + "\"" + tablename + "\"" + " SET";
		String column_values = "  ";
		List<LinkedHashMap<String, Object>> list = requesentity.getObjects();
		for (int i = 0; i < list.size(); i++) {
			LinkedHashMap<String, Object> linked_hashMap = list.get(i);
			int first_column = 1;
			for (Map.Entry<String, Object> entry : linked_hashMap.entrySet()) {

				if (first_column > 1) {
					String key_value = "\"" + entry.getKey() + "\"" + " = " + '\'' + entry.getValue() + '\'';
					column_values = column_values + ", " + key_value;
				} else {
					String key_value = "\"" + entry.getKey() + "\"" + " = " + '\'' + entry.getValue() + '\'';
					column_values = column_values + key_value;
				}

				first_column += 1;

			}
		}
		String fieldname = "ElementId";
		String query = (Quarry1 + column_values + " WHERE " + "\"" + fieldname + "\"" + " = " + elementId);
		// System.out.println(query);

		Connection con = getConnection();
		Statement st = con.createStatement();
		int rs = st.executeUpdate(query);

		String result = "Failed to update";

		List<Map<String, Object>> list1 = new LinkedList<Map<String, Object>>();
		if (rs == 1) {
			result = "fields updated successfully";
			String ScreenId = "ScreenId";
			String Query2 = "SELECT * FROM  \"" + tenantId + "\".\"" + tablename + "\"" + "  WHERE " + "\"" + ScreenId
					+ "\"" + " = " + screenId;
			ResultSet rs1 = st.executeQuery(Query2);
			ResultSetMetaData rsmd = rs1.getMetaData();
			int columnsNumber = rsmd.getColumnCount();
			while (rs1.next()) {
				Map obj = new LinkedHashMap();

				for (int i = 1; i <= columnsNumber; i++) {
					String columnValue = rs1.getString(i);
					obj.put(rsmd.getColumnName(i), columnValue);
				}
				list1.add(obj);

			}

			st.close();
			con.close();
		}
		return list1;

	}

	@Override
	public void deleteDataInScreenTableAndElementTable(@PathVariable("Screen_ID") Integer Screen_ID, String tenantId)
			throws ClassNotFoundException, SQLException {

		Integer id = Screen_ID;

		String query1 = ("Delete FROM \"" + tenantId + "\".\"ScreenTable\" where \"Screen_ID\" " + "=" + id);
		String query2 = ("Delete FROM \"" + tenantId + "\".\"ElementTable\" where \"ScreenId\" " + "=" + id);

		Connection con = getConnection();
		Statement st = con.createStatement();
		st.executeUpdate(query1);
		st.executeUpdate(query2);
		st.close();
		con.close();

	}

	@Override
	public List<Map> getUpdatedFieldsDataFromElementTable(long screenId, String tenantId)
			throws ClassNotFoundException, SQLException {
		List<Map> list1 = new LinkedList<Map>();
		String ElementTable = "ElementTable";
		String ScreenId = "ScreenId";
		String Query = ("SELECT * FROM \"" + tenantId + "\"." + "\"" + ElementTable + "\"" + "  WHERE " + "\""
				+ ScreenId + "\"" + " = " + screenId);
		Connection con = getConnection();
		Statement st = con.createStatement();

		ResultSet rs = st.executeQuery(Query);
		ResultSetMetaData rsmd = rs.getMetaData();
		int columnsNumber = rsmd.getColumnCount();
		while (rs.next()) {
			Map obj = new LinkedHashMap();

			for (int i = 1; i <= columnsNumber; i++) {
				String columnValue = rs.getString(i);
				obj.put(rsmd.getColumnName(i), columnValue);
			}
			list1.add(obj);

		}
		st.close();
		con.close();

		return list1;
	}

	@Override
	public String updateScreenTableDataOld(int id, RequestPayLoad requesentity, String tenantId)
			throws ClassNotFoundException, SQLException {

		String Quarry1 = "UPDATE \"" + tenantId + "\".\"ScreenTable\" SET";
		String column_values = "  ";
//		System.out.println(column_values);
		List<LinkedHashMap<String, Object>> list = requesentity.getObjects();
		for (int i = 0; i < list.size(); i++) {
			LinkedHashMap<String, Object> linked_hashMap = list.get(i);
			int first_column = 1;
			for (Map.Entry<String, Object> entry : linked_hashMap.entrySet()) {

				if (first_column > 1) {
					String key_value = "\"" + entry.getKey() + "\"" + " = " + '\'' + entry.getValue() + '\'';
					column_values = column_values + ", " + key_value;
				} else {
					String key_value = "\"" + entry.getKey() + "\"" + " = " + '\'' + entry.getValue() + '\'';
					column_values = column_values + key_value;
				}

				first_column += 1;

			}
		}
//		System.out.println(Quarry1 + column_values + " WHERE " + fieldname + " = " + id);
		String query = (Quarry1 + column_values + " WHERE \"Screen_ID\" = " + id);
		// System.out.println(query);
		Connection con = getConnection();
		Statement st = con.createStatement();
		int rs = st.executeUpdate(query);

		String result = "Failed to update";
//		System.out.println(rs);
		if (rs == 1) {
			result = "fields updated successfully";
		}
		st.close();
		con.close();
		return result;

	}

	@Override
	public List<Map> getTableDataByCondition(String tablename, long screenId, String tenantId)
	        throws ClassNotFoundException, SQLException {
	        
	    String query = "SELECT \"ColumnName\" FROM \"" + tenantId + "\".\"ElementTable\" WHERE \"ScreenId\" = "
	            + screenId + " AND \"ShowGrid\" = true";
	    
	    List<String> columnNames = new LinkedList<>();
	    
	    try (Connection con = getConnection();
	         Statement st = con.createStatement();
	         ResultSet rs = st.executeQuery(query)) {

	        while (rs.next()) {
	            columnNames.add(rs.getString(1));
	        }

	    }

	    List<Map> tableData = new LinkedList<>();

	    if (!columnNames.isEmpty()) {
	        String primaryKey = screenTableRepo.getPrimarykeyColumnName(tenantId, tablename);
	        String columns = "\"" + String.join("\",\"", columnNames) + "\"";

            String schema = "SELECT table_schema FROM information_schema.tables WHERE table_name = '" + tablename + "' AND (table_schema = 'public' OR table_schema = '"+tenantId+"');";

	        try (Connection con = getConnection();
	             Statement st = con.createStatement();
	             ResultSet rs = st.executeQuery(schema)) {

	            String schemaName = null;
	            

	            if (rs.next()) {
	                schemaName = rs.getString("table_schema");
	                System.out.println(schemaName);
	            }

	            String query1;

	            if (tablename.equals("client_environment")) {
	            	String masterTenantQuery = "SELECT master_tenant FROM public.client_environment WHERE delete_status = false AND tenant_id = '" + tenantId + "';";
	        		Connection connection = getConnection();
	        		Statement stmt = connection.createStatement();

	        		ResultSet rs1 = stmt.executeQuery(masterTenantQuery);
	        		String masterTenant = null;

	        		if (rs1.next()) {
	        			masterTenant = rs1.getString("master_tenant");
	        			System.out.println(masterTenant);
	        		}
	                query1 = "SELECT \"" + primaryKey + "\", " + columns + " FROM public.\"" + tablename + "\""
	                        + " WHERE delete_status = false AND master_tenant = '" + masterTenant + "';";
	            } else if (schemaName.equals("public")) {
	                query1 = "SELECT \"" + primaryKey + "\", " + columns + " FROM public.\"" + tablename + "\";";
	            } else {
	                query1 = "SELECT \"" + primaryKey + "\", " + columns + " FROM \"" + tenantId + "\".\"" + tablename + "\";";
	            }

	            try (ResultSet rs1 = st.executeQuery(query1)) {
	                ResultSetMetaData rsmd1 = rs1.getMetaData();
	                int columnsNumber1 = rsmd1.getColumnCount();

	                while (rs1.next()) {
	                    Map<String, Object> row = new LinkedHashMap<>();

	                    for (int i = 1; i <= columnsNumber1; i++) {
	                        String columnName = rsmd1.getColumnName(i);
	                        Object columnValue = rs1.getObject(i);
	                        row.put(columnName, columnValue);
	                    }

	                    tableData.add(row);
	                }
	            }
	        }

	    }

	    return tableData;
	}

	@Override
	public List<ScreenTable> getScreenByScreenType(String screenType) {

		List<ScreenTable> obje = screenTableRepo.getScreenByScreenType(screenType);
		return obje;
	}

	@Override
	public List<Map<String, Object>> getKPIScreens() {
		return screenTableRepo.getKPIScreens();

	}

	@Override
	public List<Map<String, Object>> getDashboardData() {
		// TODO Auto-generated method stub
		return screenTableRepo.getDashboardData();
		}

	
	
	@Override
	public List<Map> getAllOrgData() throws ClassNotFoundException, SQLException {
		// TODO Auto-generated method stub
		LOGGER.debug("List of getAllOrgData method started");
		List<Map> data = new LinkedList<Map>();
		String tenantID = Utils.getTenantId();
		String masterTenantQuery = "SELECT master_tenant FROM public.client_environment WHERE delete_status = false AND tenant_id = '" + tenantID + "';";
		Connection connection = getConnection();
		Statement stmt = connection.createStatement();

		ResultSet rs = stmt.executeQuery(masterTenantQuery);
		String masterTenant = null;

		if (rs.next()) {
			masterTenant = rs.getString("master_tenant");
			System.out.println(masterTenant);
		}

		String query= "SELECT id, tenant_name, tenant_id, master_tenant, role, updated_by, created_by, created_ts FROM public.client_environment WHERE delete_status = false AND master_tenant = '"+ masterTenant +"'";
		ResultSet resultSet = stmt.executeQuery(query);
		ResultSetMetaData metaData = resultSet.getMetaData();
		int colum = metaData.getColumnCount();
		while(resultSet.next()) {
			Map obj = new LinkedHashMap();
			for(int i=1;i<=colum;i++) { // changed loop condition to include the last column
				String columnValue = resultSet.getString(i);
				obj.put(metaData.getColumnName(i), columnValue);
			}
			data.add(obj);
		}
		// close ResultSet, Statement, and Connection objects
		resultSet.close();
		stmt.close();
		connection.close();
		return data;
	}
	
	@PersistenceContext(unitName = "entityManagerFactory")
	EntityManager entityManager;

	@Override
	public boolean checkBotName(String tenantId, String tenant_name,String master_tenant) {
		// TODO Auto-generated method stub
	    String checkQuery = "SELECT COUNT(*) FROM public.client_environment WHERE delete_status = 'false' AND  master_tenant = '"
	            + master_tenant + "' AND LOWER(tenant_name) = LOWER('" + tenant_name + "')";
		Query q = entityManager.createNativeQuery(checkQuery);
		Integer counter = Integer.valueOf(q.getSingleResult().toString());
		boolean result = counter == 0 ? true : false;
		return result;
	}


	@Override
	public boolean checkScreenName(String tenantId, String Screen_Name) {
		// TODO Auto-generated method stub
		String queryString = "SELECT COUNT(*) FROM \"" + tenantId + "\".\"ScreenTable\" WHERE LOWER(\"Screen_Name\") = LOWER('" + Screen_Name + "')";
		Query q = entityManager.createNativeQuery(queryString);
		Integer counter = Integer.valueOf(q.getSingleResult().toString());
		boolean result = counter == 0 ? true : false;
		return result;
	}
	
	public HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=public"+"&ApplicationName=PCS";
		ds.setJdbcUrl(url);
		ds.setIdleTimeout(6000);
		ds.setDriverClassName("org.postgresql.Driver");
		ds.setIdleTimeout(6000);
		ds.setMaxLifetime(60000);
		ds.setMinimumIdle(0);
		ds.setMaximumPoolSize(1);
		ds.setConnectionTimeout(30000);
		return ds;
	}

}
