package com.epsoft.ezflow.program;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 
 * @author lakshmi.kadali
 * 
 *         This is the kick start class of platform-common-service sprint boot
 *         application.
 *
 */

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@ComponentScan(basePackages = {"com.epsoft.ezflow.program", "com.aiotal.clientlib.authentication.*","com.aiotal.clientlib.multitenancy.*"})
public class ProgramApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProgramApplication.class, args);
	}

}
