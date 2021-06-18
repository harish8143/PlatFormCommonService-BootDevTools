package com.epsoft.ezflow.program.config;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.aiotal.clientlib.authentication.util.Utils;
import com.aiotal.clientlib.multitenancy.multitenant.TenantContextHolder;

@Component
public class CustomInterceptor implements HandlerInterceptor{
	@Value("${enablemultitenancy}")
  	 boolean enablemultitenancy;

    //unimplemented methods comes here. Define the following method so that it     
    //will handle the request before it is passed to the controller.
	   @Override
	   public boolean preHandle(
	      HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
		   if(enablemultitenancy) {
				TenantContextHolder.setTenantId(Utils.getTenantId());
				}
	      return true;
	   }
	 
	}