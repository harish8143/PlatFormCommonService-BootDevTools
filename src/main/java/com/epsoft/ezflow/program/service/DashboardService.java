package com.epsoft.ezflow.program.service;

import org.springframework.http.ResponseEntity;

public interface DashboardService {
	
	public ResponseEntity<?> getAllProjectProgress() throws Exception;
	
	public ResponseEntity<?> getAllProjectStatus() throws Exception;

}
