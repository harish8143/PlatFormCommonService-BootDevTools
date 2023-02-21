package com.epsoft.ezflow.program.controller.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.collections.map.MultiValueMap;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.DocumentsController;
import com.epsoft.ezflow.program.controller.ProjectController;
import com.epsoft.ezflow.program.service.DocumentsService;
import com.epsoft.ezflow.program.service.ProjectService;

import io.jsonwebtoken.lang.Assert;
import io.netty.handler.codec.http.HttpHeaders;

public class ProjectDocumentsMasterTest {
	
	@Mock
    private DocumentsService documentsService;

    @InjectMocks
    private DocumentsController documentsController;
	
	@Test
	public void testSaveCreateFolder_Success() throws Exception {
		Map<String, Object> response = new HashMap<>();
		response.put("message", "Folder saved successfully");
		com.epsoft.ezflow.program.model.ProjectDocumentsMaster documentData = null;
		when(documentsService.createFolder(documentData)).thenReturn((ResponseEntity<Map<String, Object>>) response);

		ResponseEntity<Map<String, Object>> result = documentsController.createFolder(documentData);

		assertEquals(HttpStatus.SC_OK, result.getStatusCode());
		assertEquals(response, result.getBody());
		
	}
	
	@Test
	public void testSaveCreateFolder_Exception() throws Exception {
		
		Throwable exception = null;
		Mockito.when(exception.getMessage()).thenReturn("error message");
        com.epsoft.ezflow.program.model.ProjectDocumentsMaster documentData = null;
		ResponseEntity<Map<String, Object>> response = documentsController.createFolder(documentData);;
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("Error occured while saving the chat message", "error message");
        
	}

	
}
