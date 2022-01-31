package com.epsoft.ezflow.program;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import com.epsoft.ezflow.program.controller.ProgramController;
import org.springframework.web.client.RestTemplate;
import org.springframework.context.annotation.Bean;
import lombok.extern.log4j.Log4j2;

/**
 * 
 * @author lakshmi.kadali
 * 
 *         This is the kick start class of platform-common-service sprint boot
 *         application.
 *
 */
@Log4j2
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@ComponentScan(basePackages = {"com.epsoft.ezflow.program.*", "com.aiotal.clientlib.authentication.*","com.aiotal.clientlib.multitenancy.*"})
public class ProgramApplication {
//	public static Logger LOGGER = Log.getLogger(ProgramController.class);

	public static void main(String[] args) {
		SpringApplication.run(ProgramApplication.class, args);
		log.info("\n\n\t\t <<<=============--------------- Platform Common Service is configured and Running Successfully!! ---------------=============>>> \n\n");
	}
	@Bean
	   public RestTemplate getRestTemplate() {
	      return new RestTemplate();
	   }

}
