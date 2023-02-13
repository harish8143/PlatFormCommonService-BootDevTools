package com.epsoft.ezflow.program.controller.test;

import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.ProjectController;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.service.ProjectService;


@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ProjectControllerTest {
	
	    @Mock
	    private ProjectService projectService;

	    @InjectMocks
	    private ProjectController projectController;

		private Throwable exception;

		private String roles;

		private String name;

		private String email;

		private Long projectId;

	    @Test
	    public void testGetProjectsByProjectId_success() {
	    
	        Long projectId = 1L;
	        Projects resources = null;
	        when(projectService.fetchResourcesByProjectId(projectId)).thenReturn(resources);

	        // when
	        ResponseEntity<?> response = projectController.fetchProjectsByProjectId(projectId);

	        // then
	        assertEquals(HttpStatus.OK, response.getStatusCode());
	        assertEquals(resources, response.getBody());
	    }

	    @Test
	    public void testGetProjectsByProjectId_exception() {
	        
	        Long projectId = 1L;
	        when(projectService.fetchResourcesByProjectId(projectId)).thenThrow(new IllegalArgumentException("Error occured while fetching programs"));

	        // when
	        ResponseEntity<?> response = projectController.fetchProjectsByProjectId(projectId);

	        // then
	        assertEquals(HttpStatus.OK, response.getStatusCode());
	        assertEquals(Constants.RECORD_NOT_FOUND, response.getBody());
	    }
	    
	    @Test
	    public void testGetAllProjectsByDept_success() {
	    	String timezone = "UTC";
	    	String roles = "user";
	    	String name = "John Doe";
	    	String email = "john.doe@example.com";
	    	List<Object> projects = new ArrayList<>();
	    	projects.add(new Object());
	    	when(projectService.fetchAllByDept(timezone, roles, name, email)).thenReturn(projects);

	        // when
	    	ResponseEntity<?> response = projectController.fetchAllProjectsByDept(timezone, roles, name, email);
	        // then
	        assertEquals(HttpStatus.OK, response.getStatusCode());
	        assertEquals(projects, response.getBody());
	    }

	    @Test
	    public void testGetAllProjectsByDept_exception() {
	    	String timezone = "UTC";
	    	String roles = "user";
	    	String name = "John Doe";
	    	String email = "john.doe@example.com";
	        when(projectService.fetchAllByDept(timezone, roles, name, email)).thenThrow(new IllegalArgumentException("Error occured while fetching programs"));

	        // when
	        ResponseEntity<?> response = projectController.fetchAllProjectsByDept(timezone, roles, name, email);

	        // then
	        assertEquals(HttpStatus.OK, response.getStatusCode());
	        assertEquals(Constants.RECORD_NOT_FOUND, response.getBody());
	    }
	    
	    @Test
		public void getQuickSnapshots() throws Exception {
			
			Mockito.when(exception.getMessage()).thenReturn("error message");
	        List<HashMap<String, Integer>> response = projectController.getQuickSnapshots(projectId, roles);;
	        Map<String, Object> expectedResponse = new HashMap<>();
	        expectedResponse.put("Error occured while saving the chat message", "error message");
	        //assertEquals(expectedResponse, "{Error occured while saving the chat message=error message}");
	       // assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
	        
		}
	    
	    
	    
	    
	    
	}


