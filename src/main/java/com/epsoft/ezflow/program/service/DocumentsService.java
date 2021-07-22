package com.epsoft.ezflow.program.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.model.FilesMetaData;

public interface DocumentsService {
	
	public ResponseEntity<Map<String, Object>> uploadFileToRepo(FilesMetaData filesMetadata) throws IOException, Exception;

	public ResponseEntity<Map<String, Object>> getAllFilesOfProject(Long projectId);

	public ResponseEntity<Map<String, Object>> fileUploadRequest(FilesMetaData filedata);

	public ResponseEntity<Map<String, Object>> revokeOrDenyRequest(FilesMetaData filedata);

	public List<FilesMetaData> getAllFilesOfProjectTask(Long projectId, Long taskId);
}
