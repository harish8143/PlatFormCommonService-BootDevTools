package com.epsoft.ezflow.program.model;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import lombok.extern.slf4j.Slf4j;
@Slf4j
public class DbConnection {
	public Connection getConnection() throws ClassNotFoundException, SQLException {
		 Class.forName("org.postgresql.Driver");
		 Connection connection = DriverManager.getConnection("jdbc:postgresql://pgpooldev:5430/eiap_dev", "postgres","PtnS6Qgn32cFmLMC");
		 log.info("Connection Established successfully");
		 return connection;
		}
}