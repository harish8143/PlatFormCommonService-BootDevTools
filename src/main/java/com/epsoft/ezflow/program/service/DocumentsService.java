package com.epsoft.ezflow.program.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;


import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.model.ProjectDocumentsMaster;

import io.swagger.models.Response;

public interface DocumentsService {
	
	public ResponseEntity<Map<String, Object>> uploadFileToRepo(FilesMetaData filesdata) throws IOException, Exception;

	public ResponseEntity<Map<String, Object>> getAllFilesOfProject(Long projectId, String timezone) throws Exception;
	
	public ResponseEntity<List<FilesMetaData>> getPagedFilesOfProject(Long projectId, String timezone) throws Exception;


	public ResponseEntity<Map<String, Object>> fileUploadRequest(FilesMetaData filedata);

	public ResponseEntity<Map<String, Object>> revokeOrDenyRequest(FilesMetaData filedata);

	public List<FilesMetaData> getAllFilesOfProjectTask(Long projectId, Long taskId);

	public ResponseEntity<Map<String, Object>> deleteUploadedFile(List<FilesMetaData> filedata) throws RepositoryException;

	public byte[] fileDownload(HttpServletResponse response, String fileName) throws RepositoryException, IOException;
	
	public InputStream fileDownloadForPDD(String fileName) throws RepositoryException, IOException;
	
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectId(Long projectId);
	
	public Map<String, Object> updateFolderName(ProjectDocumentsMaster projectDocumentsMaster);
	
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectIdAndTaskId(Long projectId, Long taskId);
	
	public ResponseEntity<Map<String, Object>> folderCreation(List<ProjectDocumentsMaster> projectDocumentsMaster) throws RepositoryException;

	public ResponseEntity<Map<String, Object>> deleteUploadedFileAndFolder(List<ProjectDocumentsMaster> projectDocumentsMaster) throws RepositoryException;
	
	public ResponseEntity<Map<String, Object>> uploadMultipleFiles(ProjectDocumentsMaster projectDocumentsMaster) throws IOException, Exception;
	
	public Map<String, Object> multifulFilesDownload(HttpServletResponse response,  List<Long> ids) throws RepositoryException, IOException;

	public ResponseEntity<Object> getDocumentLinkById(long id) throws RepositoryException, IOException, URISyntaxException;
	
	public ResponseEntity<Object> getDocumentLinkId(long id) throws RepositoryException, IOException, URISyntaxException;

	public byte[] test(long id) throws RepositoryException, IOException;

	public byte[] test2(Long id) throws RepositoryException, IOException;
	
}
