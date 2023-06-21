package com.epsoft.ezflow.program.controller;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.model.FileCategory;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.model.ProjectDocumentsMaster;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.repository.FileCategoryRepo;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.service.DocumentsService;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/document")
public class DocumentsController {
	
	@Autowired
	DocumentsService documentsService;
	
	@Autowired
	FileCategoryRepo fileCategoryRepo;
	
	@Autowired
	FilesMetaDataRepository filesMetaDataRepository;
	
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
    
    @GetMapping("/fileCategoriesbyProject")
    public List<FileCategory> fetchCategoriesbyProject(@RequestParam Long projectId){
    	List<FileCategory> resultlist = new ArrayList<>();
		List<String> categorylist= filesMetaDataRepository.findTaskCategoryByproject(projectId);
		List<FileCategory> list = fileCategoryRepo.findAll();
		List<String> TargetList = new ArrayList<>();
		TargetList.add("Template");
		list.stream().forEach(x->{
			if(categorylist.contains(x.getCategory()) && TargetList.contains(x.getCategory()))
			{
				x.setDisplay("false");
				
			}else {
				x.setDisplay("true");
			}
		});
		return list;
    	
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
    
    
    @GetMapping("/fetchFoldersDataByProjectId/{projectId}")
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectId(@PathVariable Long projectId,@RequestHeader("timezone") String timezone) {
		return documentsService.fetchFoldersDataByProjectId(projectId,timezone);
	}

 
    @PostMapping(value = "/updateFolderName")
	public ResponseEntity<Map<String, Object>> updateFolderName(@RequestBody ProjectDocumentsMaster projectDocumentsMaster) {
		Map<String, Object> response = new HashMap<>();
		response = documentsService.updateFolderName(projectDocumentsMaster);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
    
    
    @GetMapping("/fetchFoldersDataByProjectIdAndTaskId/{projectId}/{taskId}")
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectIdAndTaskId(@PathVariable Long projectId,
			@PathVariable Long taskId,@RequestHeader("timezone") String timezone) {
		return documentsService.fetchFoldersDataByProjectIdAndTaskId(projectId, taskId, timezone);
	
	}
        
    @PostMapping("/folderCreation")
    public ResponseEntity<Map<String, Object>> folderCreation(@RequestBody List<ProjectDocumentsMaster> projectDocumentsMaster) throws RepositoryException{ 	
    	return documentsService.folderCreation(projectDocumentsMaster);
    }
    
    @PostMapping("/deleteUploadedFileAndFolder")
	public ResponseEntity<Map<String, Object>> deleteUploadedFileAndFolder(@RequestBody List<ProjectDocumentsMaster> projectDocumentsMaster)
			throws RepositoryException {
		return documentsService.deleteUploadedFileAndFolder(projectDocumentsMaster);
	}
    
  
	@PostMapping(value = "/uploadMultipleFiles", consumes = "multipart/form-data" )
     @ResponseBody
 public ResponseEntity<Map<String, Object>> uploadMultipleFiles(@ModelAttribute ProjectDocumentsMaster projectDocumentsMaster) throws Exception {
   		return documentsService.uploadMultipleFiles(projectDocumentsMaster);
    }
	
	
	@PostMapping("/downloadMultifulFile")
    public Map<String, Object> downloadMultifulFile(HttpServletResponse response, @RequestBody List<Long> ids) throws RepositoryException, IOException{
    	return documentsService.multifulFilesDownload(response,ids);
    }
	
	@GetMapping("/getUploadedDocument")
    public ResponseEntity<Object> fetchDocumentLinkById(@RequestParam long id) throws RepositoryException, IOException, URISyntaxException{
    	return documentsService.getDocumentLinkById(id);
    }
	
	
	/**
	 * Deletes the uploaded folders and files based on the provided payload.
	 *
	 * @param foldersAndFilesPayload The payload containing the folders and files to be deleted.
	 *                               Each element in the list represents a folder or file and should be a map
	 *                               containing the necessary information.
	 * @return A ResponseEntity containing a map with the result of the deletion operation.
	 *         The map should include the status and any additional relevant information.
	 * @throws RepositoryException If an error occurs during the deletion process.
	 */
	@PostMapping("/delete-uploaded-folders-files")
	public ResponseEntity<Map<String, Object>> deleteUploadedFoldersAndFiles(
	        @RequestBody List<Map<String, Object>> foldersAndFilesPayload) throws RepositoryException {
	    return documentsService.deleteUploadedFoldersAndFiles(foldersAndFilesPayload);
	}

    
}
