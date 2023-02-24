package com.epsoft.ezflow.program.controller.test;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;

import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.DocumentsController;
import com.epsoft.ezflow.program.model.ProjectDocumentsMaster;
import com.epsoft.ezflow.program.service.DocumentsService;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class DocumentsControllerTest {

	@Mock
	private DocumentsService documentsService;

	@InjectMocks
	private DocumentsController documentsController;

	@InjectMocks
	 private ProjectDocumentsMaster projectDocumentsMaster;
	
	@Test
	public void testFetchFoldersDataByProjectId() {
		Long projectId = 1L;
		List<ProjectDocumentsMaster> projectDocumentsMasters = new ArrayList<>();
		projectDocumentsMasters.add(new ProjectDocumentsMaster());
		when(documentsService.fetchFoldersDataByProjectId(projectId)).thenReturn(projectDocumentsMasters);

		List<ProjectDocumentsMaster> result = documentsController.fetchFoldersDataByProjectId(projectId);

		assertEquals(projectDocumentsMasters, result);
	}

	@Test
	public void testFetchFoldersDataByProjectIdWithNoDocuments() {
		Long projectId = 1L;
		when(documentsService.fetchFoldersDataByProjectId(projectId)).thenReturn(new ArrayList<>());

		List<ProjectDocumentsMaster> result = documentsController.fetchFoldersDataByProjectId(projectId);

		assertTrue(result.isEmpty());
	}
	
	@Test
	public void testFetchFoldersDataByInvalidProjectId() {
	    Long projectId = null;
	    documentsController.fetchFoldersDataByProjectId(projectId);
	}
	
	@Test
	public void testFetchFoldersDataByProjectIdWithNullResult() {
	    Long projectId = 1L;
	    when(documentsService.fetchFoldersDataByProjectId(projectId)).thenReturn(null);

	    List<ProjectDocumentsMaster> result = documentsController.fetchFoldersDataByProjectId(projectId);

	    assertNull(result);
	}


	@Test
	public void updateFolderName_Success() {

		ProjectDocumentsMaster projectDocumentsMaster = new ProjectDocumentsMaster();
		projectDocumentsMaster.setLabel("new-folder-name");

		Map<String, Object> response = new HashMap<>();
		response.put("success", true);

		when(documentsService.updateFolderName(any(ProjectDocumentsMaster.class))).thenReturn(response);

		ResponseEntity<Map<String, Object>> result = documentsController.updateFolderName(projectDocumentsMaster);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
	}

	@Test
	public void updateFolderName_Failure() {

		ProjectDocumentsMaster projectDocumentsMaster = new ProjectDocumentsMaster();
		projectDocumentsMaster.setLabel("new-folder-name");

		Map<String, Object> response = new HashMap<>();
		response.put("success", false);

		when(documentsService.updateFolderName(any(ProjectDocumentsMaster.class))).thenReturn(response);

		ResponseEntity<Map<String, Object>> result = documentsController.updateFolderName(projectDocumentsMaster);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
	}
	
	
    @Test
	public void testFetchFoldersDataByProjectIdAndTaskId() {
		Long projectId = 1L;
		Long taskId = 2L;
		List<ProjectDocumentsMaster> projectDocumentsMasters = new ArrayList<>();
		projectDocumentsMasters.add(new ProjectDocumentsMaster());
		when(documentsService.fetchFoldersDataByProjectIdAndTaskId(projectId,taskId)).thenReturn(projectDocumentsMasters);

		List<ProjectDocumentsMaster> result = documentsController.fetchFoldersDataByProjectIdAndTaskId(projectId,taskId);

		assertEquals(projectDocumentsMasters, result);
	}
    
    @Test
    public void testFetchFoldersDataByProjectIdAndTaskIdReturnsEmptyList() {
        Long projectId = 1L;
        Long taskId = 2L;
        List<ProjectDocumentsMaster> expectedList = Collections.emptyList();
        Mockito.when(documentsService.fetchFoldersDataByProjectIdAndTaskId(projectId, taskId)).thenReturn(expectedList);

        List<ProjectDocumentsMaster> actualList = documentsController.fetchFoldersDataByProjectIdAndTaskId(projectId, taskId);

        assertTrue(actualList.isEmpty());
    }
    
    @Test
    public void testSaveCreateFolder_Success() throws Exception {
    Map<String, Object> response = new HashMap<>();
    response.put("message", "Folder saved successfully");
    List<ProjectDocumentsMaster> documentdata = null;
    when(documentsService.createFolder(documentdata)).thenReturn((ResponseEntity<Map<String, Object>>) response);
    ResponseEntity<Map<String, Object>> result = documentsController.createFolder(documentdata);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertEquals(response, result.getBody());
    }
    
    @Test
    public void testSaveCreateFolder_Exception() throws Exception {
       Throwable exception = null;
       Mockito.when(exception.getMessage()).thenReturn("error message");
       List<ProjectDocumentsMaster> documentdata = null;
       ResponseEntity<Map<String, Object>> response = documentsController.createFolder(documentdata);;
       Map<String, Object> expectedResponse = new HashMap<>();
       expectedResponse.put("Error occured while saving the chat message", "error message");
    }
    
    
	@Test
	public void testFolderCreation() throws RepositoryException {
		List<ProjectDocumentsMaster> projectDocumentsMasterList = new ArrayList<>();
		ProjectDocumentsMaster projectDocumentsMaster = new ProjectDocumentsMaster();
		projectDocumentsMaster.setProjectId(1L);
		projectDocumentsMaster.setLabel("Folder 1");
		projectDocumentsMasterList.add(projectDocumentsMaster);

		Map<String, Object> response = new HashMap<>();
		response.put("message", "Folder created successfully");

		Mockito.when(documentsService.folderCreation(projectDocumentsMasterList))
				.thenReturn(new ResponseEntity<>(response, HttpStatus.CREATED));

		ResponseEntity<Map<String, Object>> result = documentsController.folderCreation(projectDocumentsMasterList);

		Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
		Assert.assertEquals("Folder created successfully", result.getBody().get("message"));
	}
	
	@Test
    public void testDeleteUploadedFileAndFolder() throws Exception {

        List<ProjectDocumentsMaster> projectDocumentsMasters = new ArrayList<>();
        ProjectDocumentsMaster projectDocumentsMaster = new ProjectDocumentsMaster();
        projectDocumentsMaster.setId(1L);
        projectDocumentsMasters.add(projectDocumentsMaster);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("status", "success");

        when(documentsService.deleteUploadedFileAndFolder(projectDocumentsMasters)).thenReturn(new ResponseEntity<>(expectedResponse, HttpStatus.OK));

        ResponseEntity<Map<String, Object>> actualResponse = documentsController.deleteUploadedFileAndFolder(projectDocumentsMasters);

        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
        assertEquals(expectedResponse, actualResponse.getBody());
        verify(documentsService).deleteUploadedFileAndFolder(projectDocumentsMasters);
    }

}
