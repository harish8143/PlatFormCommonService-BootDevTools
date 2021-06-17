package com.epsoft.ezflow.program.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;


@Configuration
@EnableSwagger2
public class SwaggerConfig {

	@Bean
	public Docket api() {
		ParameterBuilder aParameterBuilder = new ParameterBuilder();
		java.util.List<Parameter> aParameters = new ArrayList<>();
		//for authorization
		aParameterBuilder.name("Authorization") // name of header
				.modelRef(new ModelRef("string")).parameterType("header") // type - header
				.defaultValue("Bearer em9uZTpteXBhc3N3b3Jk") // based64 of - zone:mypassword
				.required(true) // for compulsory
				.build();	
		aParameters.add(aParameterBuilder.build());

		aParameterBuilder.name("authKey")
		 .modelRef(new ModelRef("string"))
		 .parameterType("header")
		 .defaultValue("kcchilONSlksNAd0=")
		 .required(true).build();
		aParameters.add(aParameterBuilder.build()); 
		return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.any())
				.paths(PathSelectors.any()).build().globalOperationParameters(aParameters);

	}

}