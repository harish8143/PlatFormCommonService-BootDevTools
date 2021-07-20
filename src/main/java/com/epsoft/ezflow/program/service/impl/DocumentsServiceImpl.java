package com.epsoft.ezflow.program.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.jcr.Binary;
import javax.jcr.Node;
import javax.jcr.Repository;
import javax.jcr.Session;
import javax.jcr.SimpleCredentials;

import org.apache.jackrabbit.commons.JcrUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.service.DocumentsService;

@Service
public class DocumentsServiceImpl implements DocumentsService{
	
	@Value("${jackrabbit.username}")
    private String username;

    @Value("${jackrabbit.userpassword}")
    private String userPassword;

    @Value("${jackrabbit.url}")
    private String jackrabbitUrl;

    @Autowired
    FilesMetaDataRepository filesMetaDataRepository;

	@Override
	public ResponseEntity<Map<String, Object>> uploadFileToRepo(FilesMetaData filesMetadata) throws Exception {
		
		Map<String, Object> map = new HashMap<>();
        map.put("message", "File does not exist");
        ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map,HttpStatus.OK);
		File file = new File(filesMetadata.getFilePath());
	        if (file.exists()){
	        	String mimeType = Files.probeContentType(file.toPath());
	            uploadFile(file, mimeType);
	            FilesMetaData filesMetaData = new FilesMetaData();
	            filesMetaData.setCategory(filesMetadata.getCategory());
	            filesMetaData.setComments(filesMetadata.getComments());
	            filesMetaData.setFileName(file.getName());
	            filesMetaData.setFileSize(Files.size(file.toPath()));
	            filesMetaData.setProjectId(filesMetadata.getProjectId());
	            filesMetaData.setUploadedBy(Utils.getUserIdFromContext());
	            filesMetaData.setUploadedDate(new Date());
	            filesMetaDataRepository.save(filesMetaData);
	            map.put("message", "Resource Added Successfully");
	            response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
	        }
	        return response;
	}
	
	@Override
	public List<FilesMetaData> getAllFilesOfProject(Long projectId) {
		
		List<FilesMetaData> filesInfo = filesMetaDataRepository.findByProjectId(projectId);
		return filesInfo;
	}
	
	 private void uploadFile(File file, String mimeType) throws Exception{
	        Repository repository = JcrUtils.getRepository(jackrabbitUrl);
	        SimpleCredentials creds = new SimpleCredentials("admin",
	                "admin".toCharArray());
	        Session session = repository.login(creds, "default");
	        try{
	            InputStream stream = new FileInputStream(file);
	            Node folder = session.getRootNode();
	   		    Node file1 = folder.addNode(file.getName(),"nt:file"); 
				Node content = file1.addNode("jcr:content","nt:resource");
			    Binary binary = session.getValueFactory().createBinary(stream);
				content.setProperty("jcr:data",binary);
			    content.setProperty("jcr:mimeType",mimeType); 
				session.save();
				 
	        }finally{
	            session.logout();
	        }
	    }

	

}
