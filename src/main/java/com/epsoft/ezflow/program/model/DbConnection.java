//package com.epsoft.ezflow.program.model;
//
//
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.SQLException;
//
//import com.zaxxer.hikari.HikariDataSource;
//
//import lombok.extern.slf4j.Slf4j;
//@Slf4j
//public class DbConnection {
//	public Connection getConnection() throws ClassNotFoundException, SQLException {
//		 Class.forName("org.postgresql.Driver");
//		 Connection connection = DriverManager.getConnection("jdbc:postgresql://pgpooldev:5430/eiap_dev", "postgres","PtnS6Qgn32cFmLMC");
//		 log.info("Connection Established successfully");
//		 return connection;
//		}
//	
//	public HikariDataSource getDatasoureConfig(String tenantID) {
//		 HikariDataSource ds = new HikariDataSource();
//		 // ds.setPoolName("Services New" + new Date().getTime());
//		 ds.setIdleTimeout(6000);
//		 ds.setMaxLifetime(60000);
//		 ds.setMinimumIdle(0);
//		 ds.setMaximumPoolSize(5);
//		 ds.setUsername("postgres");
//		 ds.setPassword("PtnS6Qgn32cFmLMC");
//		 String environment="pgpooldev:5430";
//		 String envdb="eiap_dev";
//		 String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=" + tenantID;
//		 ds.setJdbcUrl(url);
//		 ds.setSchema(tenantID);
//		 ds.setDriverClassName("org.postgresql.Driver");
//
//		 return ds;
//	 }
//
//}