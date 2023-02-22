package com.epsoft.ezflow.program.controller.test;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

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



}
