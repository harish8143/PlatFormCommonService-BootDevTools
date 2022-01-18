package com.epsoft.ezflow.program.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;



@SuppressWarnings("deprecation")
@Configuration
public class CorsConfig extends WebMvcConfigurerAdapter {
	
	@Autowired
	private CustomInterceptor myCustomInterceptor;
	
	@Autowired
	UserValidationInterceptor userValidationInterceptor;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**").allowedMethods("GET", "POST", "PUT").allowedOrigins("*");
	}
	

	@Override
	   public void addInterceptors(InterceptorRegistry registry) {
	      registry.addInterceptor(myCustomInterceptor).addPathPatterns("/**").
          excludePathPatterns(
                  "/v2/api-docs",
                  "/swagger-resources/**",
                  "/swagger-ui.html",
                  "/webjars/**"
          );
	      
	      registry.addInterceptor(userValidationInterceptor).addPathPatterns("/**").
          excludePathPatterns(
                  "/v2/api-docs",
                  "/swagger-resources/**",
                  "/swagger-ui.html",
                  "/webjars/**"
          );
	   }
	

}

