package com.epsoft.ezflow.program.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;
import javax.servlet.http.HttpServletResponse;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.epsoft.ezflow.program.model.FilesMetaData;

public interface DocumentsService {
	
	public ResponseEntity<Map<String, Object>> uploadFileToRepo(FilesMetaData filesdata) throws IOException, Exception;

	public ResponseEntity<Map<String, Object>> getAllFilesOfProject(Long projectId, String timezone) throws Exception;
	
	public ResponseEntity<List<FilesMetaData>> getPagedFilesOfProject(Long projectId, String timezone) throws Exception;


	public ResponseEntity<Map<String, Object>> fileUploadRequest(FilesMetaData filedata);

	public ResponseEntity<Map<String, Object>> revokeOrDenyRequest(FilesMetaData filedata);

	public List<FilesMetaData> getAllFilesOfProjectTask(Long projectId, Long taskId);

	public ResponseEntity<Map<String, Object>> deleteUploadedFile(List<FilesMetaData> filedata) throws RepositoryException;

	public byte[] fileDownload(HttpServletResponse response, String fileName) throws RepositoryException, IOException;
}
