package com.epsoft.ezflow.program.service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.service.TicketService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Service
@Configuration
@RefreshScope
public class TicketServiceImpl implements TicketService
{
	public static Logger LOGGER = Logger.getLogger(TicketServiceImpl.class);
	
	@Value("${database.environment}")
	private String databaseenvironment;
	@Value("${env.db}")
	private String envdb;
	
	HikariDataSource ds1 =null;
	
	@Override
	public String fetchAllTickets() {
				
			String sql ="SELECT  \"Ticket\".\"ID\",\"Ticket\".\"Title\",\"LOB\".\"Name\" as \"Deparment\", \"Ticket_Type\".\"Name\" as \"Type\",\r\n"
					+ "\"USER\".\"FirstName\"as \"FirstName\" ,\"USER\".\"LastName\" AS \"LastName\", \r\n"
					+ "\"Ticket_Severity\".\"Name\" AS \"Severity\",\r\n"
					+ "\"Ticket\".\"CreateBy\", \"Ticket\".\"CreateDatetime\",\"Ticket\".\"UpdateDatetime\",\r\n"
					+ "\"Ticket_Status\".\"Ticket_Status\" AS \"Status\"\r\n"
					+ "FROM public.\"Ticket\"  \r\n"
					+ "INNER JOIN public.\"Ticket_Severity\" ON public.\"Ticket\".\"Severity_Id\" = public.\"Ticket_Severity\".\"ID\"\r\n"
					+ "INNER JOIN public.\"Ticket_Status\" ON public.\"Ticket\".\"Status_Id\" = public.\"Ticket_Status\".\"ID\" \r\n"
					+ "INNER JOIN public.\"LOB\" ON CAST ( public.\"Ticket\".\"Department\" AS BIGINT) = public.\"LOB\".\"ID\" \r\n"
					+ "INNER JOIN public.\"Ticket_Type\" ON  public.\"Ticket\".\"Type_Id\"  = public.\"Ticket_Type\".\"ID\" \r\n"
					+ "left outer JOIN public.\"USER\" ON public.\"Ticket\".\"Assign_Id\"= public.\"USER\".\"ID\"\r\n"
					+ "where \"Ticket\".\"CreateBy\" = '159'";
						
			String ticketData = GetJSONDataFromDB(sql);
			return ticketData;
	}

	@Override
	public Map<String, Object> deleteTicketById(Long ticketId) {
		
		Map<String, Object> response = new HashMap<>();
		HikariConfig dbConfig = new HikariConfig();
		String jdbcurl = "jdbc:postgresql://" + databaseenvironment + ":5432/" + envdb + "?currentSchema=public";
		dbConfig.setJdbcUrl(jdbcurl);
		dbConfig.setUsername("postgres");
		dbConfig.setPassword("Litchi2005");
		dbConfig.setMinimumIdle(0);
		dbConfig.setMaximumPoolSize(2);
		dbConfig.setIdleTimeout(10000);
		dbConfig.setMaxLifetime(1000);
		dbConfig.setDriverClassName("org.postgresql.Driver");
		if (ds1 == null) {
			ds1 = new HikariDataSource(dbConfig);
		}
		Connection conn;
		try {
			conn = ds1.getConnection();
			Statement stmt = conn.createStatement();
			String ticketStatusSql = "SELECT \"Status_Id\" FROM \"Ticket\" WHERE \"ID\" = '"+ticketId+"'";
			ResultSet rs = stmt.executeQuery(ticketStatusSql);
			rs.next();
			int ticketStatus = rs.getInt(1);
			
			LOGGER.info("ticketStatus ::: "+ticketStatus);
			if(ticketStatus == 1) {//newStatus
			
				String sql = "DELETE  FROM \"Ticket\" WHERE \"ID\" = '"+ticketId+"'";
				int delticket = stmt.executeUpdate(sql);
				
				LOGGER.info("delticket :: "+delticket);
				
				if(delticket == 1)
					response.put(Constants.MESSAGE, "Ticket Deleted Successfully");
				else
					response.put(Constants.MESSAGE, "Ticket Id not exists");
			}
			else
				response.put(Constants.MESSAGE, "Ticket can't be deleted");
		} catch (SQLException e) {
			//e.printStackTrace();
			LOGGER.error("Error occured while deleting Ticket "+e.getMessage());
		}
		return response;
	}
	
	
	@Override
	public String createTicketComment(String ticketCommentData) {
				
		HikariConfig dbConfig = new HikariConfig();
		String jdbcurl = "jdbc:postgresql://" + databaseenvironment + ":5432/" + envdb + "?currentSchema=public";
		dbConfig.setJdbcUrl(jdbcurl);
		dbConfig.setUsername("postgres");
		dbConfig.setPassword("Litchi2005");
		dbConfig.setMinimumIdle(0);
		dbConfig.setMaximumPoolSize(2);
		dbConfig.setIdleTimeout(10000);
		dbConfig.setMaxLifetime(1000);
		dbConfig.setDriverClassName("org.postgresql.Driver");
		if (ds1 == null) {
			ds1 = new HikariDataSource(dbConfig);
		}
		
		JSONObject json = new JSONObject(ticketCommentData);
		
		String ticketId= json.get("Ticket_Id").toString();
		String comment = json.get("Comment").toString();
		String description = json.get("Description").toString();
		String createBy =  json.get("CreateBy").toString();
		String createDatetime = json.get("CreateDatetime").toString();
		String updateBy =  json.get("UpdateBy").toString();
		String updateDatetime = json.get("UpdateDatetime").toString();
		String deleteBy = json.get("DeleteBy").toString();
		String status = json.get("Status").toString();
		
		
		LOGGER.debug("ticketId :: "+ticketId+"::"+comment+"::"+description+"::"+createBy+"::"+createDatetime+"::"+updateBy+"::"+updateDatetime+"::"+deleteBy+"::"+status);
		
		Connection conn;
		PreparedStatement pst;
		try {
			conn = ds1.getConnection();
			PreparedStatement stmt = conn.prepareStatement(
					"insert into \"Ticket_Comment\" (\"Ticket_Id\", \"Comment\",\"Description\", \"CreateBy\", \"CreateDatetime\", \"UpdateBy\",\"UpdateDatetime\",\"DeleteBy\",\"Status\") values (?, ?, ?, ?, ?, ?, ?, ?, ?)");
			stmt.setLong(1, Long.parseLong((ticketId)));
			stmt.setString(2, comment);
			stmt.setString(3, description);
			stmt.setString(4, createBy);
			stmt.setString(5, createDatetime);
			stmt.setString(6, updateBy);
			stmt.setString(7, updateDatetime);
			stmt.setString(8, deleteBy);
			stmt.setBoolean(9, true);
			
			int x = stmt.executeUpdate();
			conn.close();
			
			if(x == 1)
				return "TicketComment added successfully.";
			else
				return "Unable to add TicketComment.";
			
		}
		catch(SQLException e) {
			LOGGER.error("Error occured while adding Ticket "+e.getMessage());
			return e.getMessage();
		}	
		
	}

	@Override
	public String getTicketComment(Long ticketId) {
		
		String sql = "SELECT  \"Ticket_Comment\".\"ID\",\"Ticket_Comment\".\"Ticket_Id\",\"Ticket_Comment\".\"Comment\", \"Ticket_Comment\".\"Description\",\r\n"
				+ "\"Ticket_Comment\".\"CreateBy\",\"Ticket_Comment\".\"CreateDatetime\",\r\n"
				+ "\"Ticket_Comment\".\"UpdateBy\",\"Ticket_Comment\".\"UpdateDatetime\",\r\n"
				+ "\"Ticket_Comment\".\"DeleteBy\",\"Ticket_Comment\".\"DeleteDatetime\",\r\n"
				+ "\"Ticket_Comment\".\"Status\",\"USER\".\"UserName\" FROM public.\"Ticket_Comment\" \r\n"
				+ "INNER JOIN public.\"USER\" ON CAST (public.\"Ticket_Comment\".\"CreateBy\"AS BIGINT) = public.\"USER\".\"ID\"\r\n"
				+ "WHERE \"Ticket_Comment\".\"Ticket_Id\" ='1190'";
		
		String ticketCommentData = GetJSONDataFromDB(sql);
		return ticketCommentData;
	}
	
	public String GetJSONDataFromDB(String sql) {
		HikariConfig dbConfig = new HikariConfig();
		String jdbcurl = "jdbc:postgresql://" + databaseenvironment + ":5432/" + envdb + "?currentSchema=public";
		dbConfig.setJdbcUrl(jdbcurl);
		dbConfig.setUsername("postgres");
		dbConfig.setPassword("Litchi2005");
		dbConfig.setMinimumIdle(0);
		dbConfig.setMaximumPoolSize(2);
		dbConfig.setIdleTimeout(10000);
		dbConfig.setMaxLifetime(1000);
		dbConfig.setDriverClassName("org.postgresql.Driver");
		if (ds1 == null) {
			ds1 = new HikariDataSource(dbConfig);
		}
		Connection conn;
		JSONArray jsonArray = new JSONArray();
		try {
			conn = ds1.getConnection();
			PreparedStatement pst;
			
			pst = conn.prepareStatement(sql);
			
			ResultSet results = pst.executeQuery();
			ResultSetMetaData rsmd = results.getMetaData(); 
			
			int columnCount = rsmd.getColumnCount();
			int j=0;
			while (results.next()) {
	        	JSONObject obj = new JSONObject();
	            for (int i = 1; i < columnCount+1; i++) {
	            	String column_name = rsmd.getColumnName(i);
	            	if(results.getObject(column_name) == null)
                        obj.put(column_name, "");
	            	else
	            		obj.put(column_name, results.getObject(column_name)); 	
	            	}
	            jsonArray.put(j++,obj);
	           
	        }
			
		} catch (SQLException e) {
			LOGGER.error(e.getMessage());
		}
		return jsonArray.toString(1);
		
	}
	
	
}
		
		
			
		
		
	
	
	


