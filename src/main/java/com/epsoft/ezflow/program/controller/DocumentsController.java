package com.epsoft.ezflow.program.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.model.FileCategory;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.repository.FileCategoryRepo;
import com.epsoft.ezflow.program.service.DocumentsService;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/document")
public class DocumentsController {
	
	@Autowired
	DocumentsService documentsService;
	
	@Autowired
	FileCategoryRepo fileCategoryRepo;
	
    @PostMapping(value = "/uploadResource", consumes =  "multipart/form-data" )
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadResource(@ModelAttribute FilesMetaData filesdata) throws Exception {
    	
    	return documentsService.uploadFileToRepo(filesdata);
       
    }

    @GetMapping("/uploadedFilesInfo/{projectId}")
    public ResponseEntity<Map<String, Object>> uploadedFilesData(@PathVariable Long projectId, @RequestHeader String timezone) throws Exception {
    	
    	return documentsService.getAllFilesOfProject(projectId,timezone);
    	
    }
    @GetMapping("/uploadedFilespaged/{projectId}")
    public ResponseEntity<List<FilesMetaData>> uploadedFilesDatapaged(@PathVariable Long projectId, @RequestHeader String timezone) throws Exception {
    	
    	return documentsService.getPagedFilesOfProject(projectId,timezone);
    	
    }
    
    @PostMapping("/requestFileToUpload")
    public ResponseEntity<Map<String, Object>> requestToUpload(@RequestBody FilesMetaData filedata){
    	
    	return documentsService.fileUploadRequest(filedata);
    }
    
    @PostMapping("/revokeorDenyFileRequest")
    public ResponseEntity<Map<String, Object>> revokeOrDeny(@RequestBody FilesMetaData filedata){
    	
    	return documentsService.revokeOrDenyRequest(filedata);
    }
    
    @GetMapping("/tasksAttachments/{projectId}/{taskId}")
    public List<FilesMetaData> taskuploadedFilesData(@PathVariable Long projectId, @PathVariable Long taskId) {
    	
    	return documentsService.getAllFilesOfProjectTask(projectId, taskId);
    }
    	
    @GetMapping("/fileCategories")
    public List<FileCategory> fetchCategories(){
    	return fileCategoryRepo.findAll();
    	
    }
    
    @PostMapping("/deleteUploadedFile")
    public ResponseEntity<Map<String, Object>> deleteFile(@RequestBody List<FilesMetaData> filedata) throws RepositoryException{
    	
    	return documentsService.deleteUploadedFile(filedata);
    }
    
    @PostMapping("/downloadFile")
    public List<byte[]> downloadFile(HttpServletResponse response, @RequestBody List<String> fileNames) throws RepositoryException, IOException{
    	List<byte[]> list = new ArrayList<>();
    	for (String fileName : fileNames) {
    		list.add(documentsService.fileDownload(response,fileName));
		}
    	return list; 
    }

 
}
