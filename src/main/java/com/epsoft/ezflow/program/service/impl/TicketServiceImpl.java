package com.epsoft.ezflow.program.service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.epsoft.ezflow.program.service.TicketService;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class TicketServiceImpl implements TicketService
{
	
	@Value("${database.environment}")
	private String databaseenvironment;
	@Value("${env.db}")
	private String envdb;
	
	HikariDataSource ds1 =null;
	
	@Override
	public String fetchAllTickets() {
		// TODO Auto-generated method stub
		HikariConfig dbConfig = new HikariConfig();
		String username = null;
		String jdbcurl = "jdbc:postgresql://" + databaseenvironment + ":5432/" + envdb + "?currentSchema=public";
		dbConfig.setJdbcUrl(jdbcurl);
		dbConfig.setUsername("postgres");
		dbConfig.setPassword("Litchi2005");
		dbConfig.setMinimumIdle(1);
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
						
			//String sql = "SELECT * FROM \"Ticket\" ";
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
		            //System.out.println("obj"+j +" :: "+obj);
		        	jsonArray.put(j++,obj);
		           
		        }
		       
		        //System.out.println("jsonArray :: "+jsonArray.toString(1));
		       
			conn.close();
	
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return jsonArray.toString(1);
	}
	
	
	
}
		
		
			
		
		
	
	
	


