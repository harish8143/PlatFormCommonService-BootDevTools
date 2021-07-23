package com.epsoft.ezflow.program.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.jcr.Binary;
import javax.jcr.Node;
import javax.jcr.PathNotFoundException;
import javax.jcr.Repository;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.SimpleCredentials;

import org.apache.commons.io.IOUtils;
import org.apache.jackrabbit.commons.JcrUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.service.DocumentsService;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/document")
public class DocumentsController {
	
	@Autowired
	DocumentsService documentsService;
	
    @PostMapping(value = "/uploadResource", consumes =  "multipart/form-data" )
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadResource(@ModelAttribute FilesMetaData filesdata) throws Exception {
    	
    	return documentsService.uploadFileToRepo(filesdata);
       
    }

    @GetMapping("/uploadedFilesInfo/{projectId}")
    public ResponseEntity<Map<String, Object>> uploadedFilesData(@PathVariable Long projectId) {
    	
    	return documentsService.getAllFilesOfProject(projectId);
    	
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
    	
 
}
