package com.epsoft.ezflow.program.config;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.zaxxer.hikari.HikariDataSource;

@Component
public class UserValidationInterceptor implements HandlerInterceptor {
	
	@PersistenceContext(unitName = "entityManagerFactory")
	EntityManager entityManager;

	@Value("${environment}")
	String environment;

	@Value("${envusername}")
	String envusername;

	@Value("${envpassword}")
	String envpassword;

	@Value("${envdb}")
	String envdb;
	
	@SuppressWarnings("deprecation")
	@Override
	   public boolean preHandle(
	      HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
			String userId = null;
			boolean returnStatus = true;
			
		  if(null != request.getUserPrincipal())
			  userId =  request.getUserPrincipal().getName();
		  else {
			  Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			  if(null != authentication)
				  userId = authentication.getName();
			  if(userId != null && userId.equalsIgnoreCase("anonymousUser")) {
				  Object principal = SecurityContextHolder.getContext().getAuthentication()
	                      .getPrincipal();
				  if (principal instanceof UserDetails) {
					  userId = ((UserDetails)principal).getUsername();
					} else {
						userId = principal.toString();
					}
			  }
		  }
		  
		  returnStatus = getUserStatus(userId);
		  if(!returnStatus) {
			  response.setStatus(401);
		  }
			  
	      return returnStatus;
	   }
	
	public boolean getUserStatus(String user) {
		String userStatus = null;
		JdbcTemplate jdbcTemplate = new JdbcTemplate();
		jdbcTemplate.setDataSource(getDatasoureConfig());

		String query = "select user_role_status from public.user_application_roles where user_id = "
					+ "'" + user + "'";
		
		try {
			userStatus = jdbcTemplate.queryForObject(query, String.class);
		}catch (EmptyResultDataAccessException e) {
			userStatus = "UNKNOWN";
		} catch (Exception e) {
			userStatus = "UNKNOWN";
		}
		
		
		if (userStatus !=null && userStatus.equals("ACTIVE")) { 
			return true;
		} else if (userStatus.equals("UNKNOWN")) {
			return false;
		}
		return false;
	}
	
	private HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=public"+"&ApplicationName=PCS";
		ds.setJdbcUrl(url);
		ds.setSchema("public");
		ds.setDriverClassName("org.postgresql.Driver");
		ds.setIdleTimeout(6000);
		ds.setMaxLifetime(60000);
		ds.setMinimumIdle(0);
		ds.setMaximumPoolSize(1);
		ds.setConnectionTimeout(30000);
		return ds;
	}

}
