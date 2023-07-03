package com.epsoft.ezflow.program.service.impl;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

import org.apache.http.HttpHeaders;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClientBuilder;
import org.json.JSONObject;
import org.springframework.http.MediaType;


import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.jcr.Binary;
import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.Repository;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.SimpleCredentials;
import javax.servlet.http.HttpServletResponse;


import org.apache.commons.io.IOUtils;
import org.apache.jackrabbit.commons.JcrUtils;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.web.multipart.MultipartFile;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.ResponseCode;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.model.ProjectDocumentsMaster;
import com.epsoft.ezflow.program.model.ProjectRecentActivities;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.repository.ProjectDocumentsMasterRepo;
import com.epsoft.ezflow.program.repository.ProjectRecentActivitiesRepo;
import com.epsoft.ezflow.program.service.DocumentsService;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
@Configuration
@RefreshScope
public class DocumentsServiceImpl implements DocumentsService {

	@Value("${jackrabbit.username}")
	private String username;

	@Value("${jackrabbit.userpassword}")
	private String userPassword;

	@Value("${jackrabbit.url}")
	private String jackrabbitUrl;

	@Autowired
	FilesMetaDataRepository filesMetaDataRepository;
	
	@Autowired
	ProjectDocumentsMasterRepo projectDocumentsMasterRepo;
	
	@Autowired
	ProjectRecentActivitiesRepo projectRecentActivitiesRepo;

	@Override
	public ResponseEntity<Map<String, Object>> uploadFileToRepo(FilesMetaData filesMetadata) throws Exception {

		Map<String, Object> map = new HashMap<>();
		map.put("message", "File does not exist");
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
//		File file = new File(filesMetadata.getFilePath());
		List<MultipartFile> file = filesMetadata.getFilePath();
		for (MultipartFile multipartFile : file) {

			String mimeType = multipartFile.getContentType();
			uploadFile(multipartFile, mimeType);
			FilesMetaData filesMetaData = new FilesMetaData();
			if (filesMetadata.getId() != null) {
				filesMetaData.setId(filesMetadata.getId());
			}
			if (filesMetadata.getTaskId() != null) {
				filesMetaData.setTaskId(filesMetadata.getTaskId());
			}
			filesMetaData.setCategory(filesMetadata.getCategory());
			filesMetaData.setComments(filesMetadata.getComments());
			filesMetaData.setFileName(multipartFile.getOriginalFilename());
			filesMetaData.setFileSize(multipartFile.getSize());
			filesMetaData.setProjectId(filesMetadata.getProjectId());
			filesMetaData.setUploadedBy(Utils.getUserIdFromContext());
			filesMetaData.setStatus("ACCEPTED");
			filesMetaData.setUploadedDate(getCurrentTime());
			filesMetaDataRepository.save(filesMetaData);
		}
		map.put("message", "Resource Added Successfully");
		response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);

		return response;
	}

	@Override
	public ResponseEntity<Map<String, Object>> getAllFilesOfProject(Long projectId, String timezone) throws Exception {

		Map<String, Object> map = new HashMap<>();
		List<FilesMetaData> filesInfo = filesMetaDataRepository.findByProjectId(projectId);
		List<FilesMetaData> acceptedFiles = new ArrayList<>();
		List<FilesMetaData> requestedFiles = new ArrayList<>();
		for (FilesMetaData filesMetaData : filesInfo) {
			if (filesMetaData.getStatus().equalsIgnoreCase("ACCEPTED")) {
				filesMetaData
						.setUploadedDate(TimezoneConverter.getLocalDateTime(filesMetaData.getUploadedDate(), timezone));
				acceptedFiles.add(filesMetaData);
			} else if (filesMetaData.getStatus().equalsIgnoreCase("REQUESTED")) {
				filesMetaData
						.setUploadedDate(TimezoneConverter.getLocalDateTime(filesMetaData.getUploadedDate(), timezone));
				requestedFiles.add(filesMetaData);
			}

		}
		map.put("uploadedFiles", acceptedFiles);
		map.put("requestedFiles", requestedFiles);
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		return response;
	}

	@Override
	public ResponseEntity<List<FilesMetaData>> getPagedFilesOfProject(Long projectId, String timezone)
			throws Exception {

		Pageable sortedByDateDesc = PageRequest.of(0, 5, Sort.by("uploaded_date").descending());
		List<FilesMetaData> filesInfo = filesMetaDataRepository.findPaged(sortedByDateDesc, projectId);

		for (FilesMetaData filesMetaData : filesInfo) {
			filesMetaData
					.setUploadedDate(TimezoneConverter.getLocalDateTime(filesMetaData.getUploadedDate(), timezone));
		}

		ResponseEntity<List<FilesMetaData>> response = new ResponseEntity<List<FilesMetaData>>(filesInfo,
				HttpStatus.OK);
		return response;
	}

	private void uploadFile(MultipartFile file, String mimeType) throws Exception {
		Repository repository = JcrUtils.getRepository(jackrabbitUrl);
		SimpleCredentials creds = new SimpleCredentials("admin", "admin".toCharArray());
		Session session = repository.login(creds, "default");
		try {
//	            InputStream stream = new FileInputStream(file);
			Node folder = session.getRootNode();
			Node file1 = folder.addNode(file.getOriginalFilename(), "nt:file");
			Node content = file1.addNode("jcr:content", "nt:resource");
			Binary binary = session.getValueFactory().createBinary(file.getInputStream());
			content.setProperty("jcr:data", binary);
			content.setProperty("jcr:mimeType", mimeType);
			session.save();

		} finally {
			session.logout();
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> fileUploadRequest(FilesMetaData filedata) {
		FilesMetaData filemetadata = new FilesMetaData();
		filemetadata.setCategory(filedata.getCategory());
		filemetadata.setProjectId(filedata.getProjectId());
		filemetadata.setRequestFrom(filedata.getRequestFrom());
		filemetadata.setRequestTo(filedata.getRequestTo());
		filemetadata.setComments(filedata.getComments());
		filemetadata.setStatus("REQUESTED");
		filemetadata.setUploadedDate(getCurrentTime());
		filesMetaDataRepository.save(filemetadata);
		Map<String, Object> map = new HashMap<>();
		map.put("message", "File requested successfully");
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		return response;
	}

	@Override
	public ResponseEntity<Map<String, Object>> revokeOrDenyRequest(FilesMetaData filedata) {

		Map<String, Object> map = new HashMap<>();
		if (filedata.getRequestFrom().equalsIgnoreCase(Utils.getUserIdFromContext())) {
			filedata.setStatus("REVOKED");
			map.put("message", "Request revoked successfully");
		}
		if (filedata.getRequestTo().equalsIgnoreCase(Utils.getUserIdFromContext())) {
			filedata.setStatus("DENIED");
			map.put("message", "Request for file has been denied");
		}
		filesMetaDataRepository.save(filedata);
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		return response;
	}
	
		@Override
	public List<FilesMetaData> getAllFilesOfProjectTask(Long projectId, Long taskId) {
		Map<String, Object> map = new HashMap<>();
		List<FilesMetaData> filesInfo = filesMetaDataRepository.findByProjectIdAndTaskId(projectId, taskId);
		return filesInfo;
	}

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

	@Override
	public ResponseEntity<Map<String, Object>> deleteUploadedFile(List<FilesMetaData> filedata)
			throws RepositoryException {

		Map<String, Object> map = new HashMap<>();
		Repository repository = JcrUtils.getRepository(jackrabbitUrl);
		Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
		Node folder = session.getRootNode();
		for (FilesMetaData filesMetaData : filedata) {
			Node file = folder.getNode(filesMetaData.getFileName());
			file.remove();
			session.save();
			filesMetaDataRepository.deleteById(filesMetaData.getId());
		}
		session.logout();
		map.put("message", "File deleted successfully");
		return new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
	}

	@Override
	public byte[] fileDownload(HttpServletResponse response, String fileName) throws RepositoryException, IOException {

		Map<String, Object> map = new HashMap<>();
		Repository repository = JcrUtils.getRepository(jackrabbitUrl);
		Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
		Node folder = session.getRootNode();
		Node file = folder.getNode(fileName);
		Node content = file.getNode("jcr:content");
		String path = content.getPath();
		Binary bin = session.getNode(path).getProperty("jcr:data").getBinary();
		InputStream stream = bin.getStream();
		return IOUtils.toByteArray(stream);
//        response.setContentType("application/pdf");
//        response.setHeader("Content-Disposition",
//            "attachment; filename=" +fileName);
//		  File f = new File(fileName);
//	      FileUtils.copyInputStreamToFile(stream, f);
//	      return new InputStreamResource(new FileInputStream(f));
	}
	
	@Override
	public InputStream fileDownloadForPDD(String fileName)
			throws RepositoryException, IOException {
       
		HashMap<String, byte[]> filedata = new HashMap<>();
		Repository repository = JcrUtils.getRepository(jackrabbitUrl);
		Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
		Node folder = session.getRootNode();
		Node file = folder.getNode(fileName);
		Node content = file.getNode("jcr:content");
		String path = content.getPath();
		Binary bin = session.getNode(path).getProperty("jcr:data").getBinary();
		InputStream stream = bin.getStream();
		return stream;
			
			//filedata.put(fileName, Base64Utils.encode(IOUtils.toByteArray(stream)));
			// IOUtils.toByteArray(stream);
		
	}
	
	
	@Override
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectId(Long projectId, String timezone) {
		
		List<ProjectDocumentsMaster> projectDocumentsMaster = projectDocumentsMasterRepo.findByProjectId(projectId);
		for(ProjectDocumentsMaster eachProjectDocumentsMaster:projectDocumentsMaster) {
			try {
				eachProjectDocumentsMaster.setUploadedDate(TimezoneConverter.getLocalDateTime(eachProjectDocumentsMaster.getUploadedDate(), timezone));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return projectDocumentsMaster;

	}
	
	
	@Override
	public Map<String, Object> updateFolderName(ProjectDocumentsMaster projectDocumentsMaster) {
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		Map<String, Object> map = new HashMap<>();
		Optional<ProjectDocumentsMaster> projectDocumentsMasterData = projectDocumentsMasterRepo.findById(projectDocumentsMaster.getId());
		Optional<ProjectDocumentsMaster> projectDocument = projectDocumentsMasterRepo.findById(projectDocumentsMaster.getId());
		if (projectDocumentsMasterData.isPresent()) {
			ProjectDocumentsMaster newProjectDocumentsMaster = projectDocumentsMasterData.get();
			newProjectDocumentsMaster.setProjectId(projectDocumentsMaster.getProjectId());
			newProjectDocumentsMaster.setLabel(projectDocumentsMaster.getLabel());
			newProjectDocumentsMaster.setFileSize(projectDocumentsMaster.getFileSize());
			newProjectDocumentsMaster.setUploadedBy(projectDocumentsMaster.getUploadedBy());
			newProjectDocumentsMaster.setTaskId(projectDocumentsMaster.getTaskId());
			newProjectDocumentsMaster.setKey(projectDocumentsMaster.getKey());
			newProjectDocumentsMaster.setDataType(projectDocumentsMaster.getDataType());
			newProjectDocumentsMaster.setChildId(projectDocumentsMaster.getChildId());
			projectDocumentsMasterRepo.save(newProjectDocumentsMaster);
//			if (projectDocumentsMaster.getLabel() != null && !projectDocument.get().getLabel().equals(projectDocumentsMaster.getLabel())) {
//				ProjectRecentActivities folderRename = new ProjectRecentActivities();
//				String message = "Updated the folder name from "+projectDocument.get().getLabel()+" to "+projectDocumentsMaster.getLabel();
//				folderRename.setProjectId(projectDocumentsMaster.getProjectId());
//				folderRename.setActivity(message);
//				folderRename.setLastModifiedByEmail(userEmail);
//				folderRename.setLastModifiedUsername(userName);
//				folderRename.setLastModifiedTimestamp(getCurrentTime());
//				projectRecentActivitiesRepo.save(folderRename);
//			}
			
			
			map.put("folder", newProjectDocumentsMaster);
			map.put("message", "Folder Updated Successfully");
		}
		return map;
	}

	
	@Override
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectIdAndTaskId(Long projectId, Long taskId, String timezone) {
		
		List<ProjectDocumentsMaster> projectDocumentsMaster = projectDocumentsMasterRepo.findByProjectIdAndTaskId(projectId, taskId);
		for(ProjectDocumentsMaster eachProjectDocumentsMaster:projectDocumentsMaster) {
			try {
				eachProjectDocumentsMaster.setUploadedDate(TimezoneConverter.getLocalDateTime(eachProjectDocumentsMaster.getUploadedDate(), timezone));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return projectDocumentsMaster;

	}
	
	
	@Override
	public ResponseEntity<Map<String, Object>> folderCreation(List<ProjectDocumentsMaster> projectDocumentsMaster) throws RepositoryException {

		Map<String, Object> map = new HashMap<>();
		List<Object> list = new ArrayList<Object>();
		try {
			for (ProjectDocumentsMaster projectDocumentsMasterData : projectDocumentsMaster) {
				projectDocumentsMasterData.setUploadedDate(getCurrentTime());
				projectDocumentsMasterData.setUploadedBy(Utils.getUserIdFromContext());
				ProjectDocumentsMaster documentdata=projectDocumentsMasterRepo.save(projectDocumentsMasterData);
				list.add(documentdata);		
			}
		}
		catch (Exception e) {
			map.put("message","Error occured while creating the folder");
		}
		map.put("message", "folder created successfully" );
		map.put("data", list);
		return new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
	}

	@Override
	public ResponseEntity<Map<String, Object>> deleteUploadedFileAndFolder(List<ProjectDocumentsMaster> projectDocumentsMaster)
			throws RepositoryException {
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		Map<String, Object> map = new HashMap<>();
		Long projectId = null;
		for (ProjectDocumentsMaster projectDocumentsMasterData : projectDocumentsMaster) {
			if (projectDocumentsMasterData.getDataType().toString().equalsIgnoreCase("folder")) {
				projectId = projectDocumentsMasterData.getProjectId();
				projectDocumentsMasterRepo.deleteById(projectDocumentsMasterData.getId());
			}
			else {
				Repository repository = JcrUtils.getRepository(jackrabbitUrl);
				Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
				Node folder = session.getRootNode();
				Node file = folder.getNode(projectDocumentsMasterData.getLabel());
				file.remove();
				session.save();
				projectDocumentsMasterRepo.deleteById(projectDocumentsMasterData.getId());
				session.logout();
			}
		}
		ProjectRecentActivities deleteFolder = new ProjectRecentActivities();
		String message = "Deleted the Folder or File";
		deleteFolder.setProjectId(projectId);
		deleteFolder.setActivity(message);
		deleteFolder.setLastModifiedByEmail(userEmail);
		deleteFolder.setLastModifiedUsername(userName);
		deleteFolder.setLastModifiedTimestamp(getCurrentTime());
		projectRecentActivitiesRepo.save(deleteFolder);
		
		
		map.put("message", "File or folder deleted successfully");
		return new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
	}
	
	
	@Override
	public ResponseEntity<Map<String, Object>> uploadMultipleFiles(ProjectDocumentsMaster projectDocumentsMaster)
			throws Exception {
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		JSONObject result = new JSONObject();
		
		ProjectDocumentsMaster resultdoc = new ProjectDocumentsMaster();
		String fileids = projectDocumentsMaster.getFileUniqueIds();
		JSONParser parser = new JSONParser();
		org.json.simple.JSONArray jsonList = (org.json.simple.JSONArray) parser.parse(fileids);
		List<String> fileUniqueIds = new ArrayList<String>();
		List<Object> list = new ArrayList<>();
		jsonList.forEach(x -> {
			fileUniqueIds.add(x.toString());
		});
		int i = 0;
		Map<String, Object> map = new HashMap<>();
		map.put("message", "File does not exist");
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		List<MultipartFile> file = projectDocumentsMaster.getFilePath();
		
		for (MultipartFile multipartFile : file) {
			String mimeType = multipartFile.getContentType();
			uploadFile(multipartFile, mimeType);
			ProjectDocumentsMaster projectDocumentsMasterData = new ProjectDocumentsMaster();
			projectDocumentsMasterData.setLabel(multipartFile.getOriginalFilename());
			projectDocumentsMasterData.setFileSize(multipartFile.getSize());
			projectDocumentsMasterData.setProjectId(projectDocumentsMaster.getProjectId());
			projectDocumentsMasterData.setUploadedBy(Utils.getUserIdFromContext());
			projectDocumentsMasterData.setUploadedDate(getCurrentTime());
			projectDocumentsMasterData.setTaskId(projectDocumentsMaster.getTaskId());
			String fileName = multipartFile.getOriginalFilename();
			String[] parts = fileName.split("\\."); // split the filename using dot as delimiter
			String extension = parts[parts.length-1]; // get the last part of the filename
			projectDocumentsMasterData.setDataType(extension);
			projectDocumentsMasterData.setChildId(projectDocumentsMaster.getChildId());
			projectDocumentsMasterData.setKey(fileUniqueIds.get(i));
			i++;
			ProjectDocumentsMaster filesData =projectDocumentsMasterRepo.save(projectDocumentsMasterData);
			list.add(filesData);
		}
		
		ProjectRecentActivities uploadFiles = new ProjectRecentActivities();
		String message = "Uploaded the File or Image";
		uploadFiles.setProjectId(projectDocumentsMaster.getProjectId());
		uploadFiles.setActivity(message);
		uploadFiles.setLastModifiedByEmail(userEmail);
		uploadFiles.setLastModifiedUsername(userName);
		uploadFiles.setLastModifiedTimestamp(getCurrentTime());
		projectRecentActivitiesRepo.save(uploadFiles);
		
		map.put("message", "File uploaded Successfully");
		map.put("data", list);
		response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		return response;
	}
	
	
	@Override
	public Map<String, Object> multifulFilesDownload(HttpServletResponse response, List<Long>  ids) throws RepositoryException, IOException {
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		Map<String, Object> responseData = new HashMap<>();
		List<Object> list = new ArrayList<>();
		Long projectId = null;
    	for (Long id : ids) {
    		Map<String, Object> map = new HashMap<>();
    		Repository repository = JcrUtils.getRepository(jackrabbitUrl);
    		Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
    		Node folder = session.getRootNode();
    		String labelName = projectDocumentsMasterRepo.findLabelNameId(id);
    		Node file = folder.getNode(labelName);
    		Node content = file.getNode("jcr:content");
    		String path = content.getPath();
    		Binary bin = session.getNode(path).getProperty("jcr:data").getBinary();
    		InputStream stream = bin.getStream();
    		byte[] data =  IOUtils.toByteArray(stream);
    		ProjectDocumentsMaster dowloadedData = null;
    		dowloadedData = projectDocumentsMasterRepo.getDataBasedOnId(id);
    		System.out.println(dowloadedData);
    		String label= dowloadedData.getLabel();
    		String dataType = dowloadedData.getDataType();
    		Long fileSize = dowloadedData.getFileSize();
    		projectId = dowloadedData.getProjectId();
    		map.put("label", label);
    		map.put("dataType", dataType);
    		map.put("fileSize", fileSize);
    		map.put("data", data);
    		list.add(map);
		}
//    	ProjectRecentActivities dowloadedFile = new ProjectRecentActivities();
//		String message = "Dowloaded the File or Image";
//		dowloadedFile.setProjectId(projectId);
//		dowloadedFile.setActivity(message);
//		dowloadedFile.setLastModifiedByEmail(userEmail);
//		dowloadedFile.setLastModifiedUsername(userName);
//		dowloadedFile.setLastModifiedTimestamp(getCurrentTime());
//		projectRecentActivitiesRepo.save(dowloadedFile);
    	
    	responseData.put("message","downloaded successfully");
    	responseData.put("code",ResponseCode.SUCCESS.getCode());
    	responseData.put("data",list);	
		return responseData;
	}
	  
	  @Override
	  public ResponseEntity<Object> getDocumentLinkById(long id) throws RepositoryException, IOException, URISyntaxException {
		  log.debug("Fetching Document By Id : " + id);
		  Repository repository = JcrUtils.getRepository(jackrabbitUrl);
  		  Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
  		  Node folder = session.getRootNode();
  		  String labelName = projectDocumentsMasterRepo.findLabelNameId(id);
  		  String documentLink = null;
  		  NodeIterator iter = folder.getNodes();
  		  while (iter.hasNext()) {
  		    Node node = iter.nextNode();
  		    if (node.hasProperty("jcr:content/jcr:title")) {
  		        String title = node.getProperty("jcr:content/jcr:title").getString();
  		        if (title.equals(labelName)) {
  		            String documentPath = node.getPath();
  		            documentLink = jackrabbitUrl + documentPath.substring(1);
  		            break;
  		        }
  		    }
  		}
  		ResponseEntity<Object> response = new ResponseEntity<Object>(documentLink, HttpStatus.OK);
		return response;  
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
	  
	  @Override
		public ResponseEntity<Map<String, Object>> deleteUploadedFoldersAndFiles(List<Map<String, Object>> foldersAndFilesPayload) throws RepositoryException {
			Map<String, Object> response = new HashMap<>();
			String userName = Utils.getUserName();
			String userEmail = Utils.getUserIdFromContext();
			Long projectId = null;
			List<Object> folderOrfileids = new ArrayList<>();
		    
		    for (Map<String, Object> map : foldersAndFilesPayload) {
		        retrieveIdValues(map, folderOrfileids);
		    }
		    
		   for(Object eachFileOrFoldersids :folderOrfileids) { 
			    ProjectDocumentsMaster projectDocumentsMaster = projectDocumentsMasterRepo.fetchFolderOrFileData(eachFileOrFoldersids);
			     projectId = projectDocumentsMaster.getProjectId();  
			    if (projectDocumentsMaster.getDataType().toString().equalsIgnoreCase(Constants.UPLOADED_DOCUMENT_DATA_TYPE)) {
					projectDocumentsMasterRepo.deleteById(projectDocumentsMaster.getId());
				}
				else {
					Repository repository = JcrUtils.getRepository(jackrabbitUrl);
					Session session = repository.login(new SimpleCredentials(username, userPassword.toCharArray()));
					Node folder = session.getRootNode();
					Node file = folder.getNode(projectDocumentsMaster.getLabel());
					file.remove();
					session.save();
					projectDocumentsMasterRepo.deleteById(projectDocumentsMaster.getId());
					session.logout();
				}
		   } 
		   
		   	ProjectRecentActivities deleteFolder = new ProjectRecentActivities();
			String message = Constants.DOCUMENTS_RECENT_ACTIVITIES_MESSAGE;
			deleteFolder.setProjectId(projectId);
			deleteFolder.setActivity(message);
			deleteFolder.setLastModifiedByEmail(userEmail);
			deleteFolder.setLastModifiedUsername(userName);
			deleteFolder.setLastModifiedTimestamp(getCurrentTime());
			projectRecentActivitiesRepo.save(deleteFolder);

			log.info(Constants.DOCUMENTS_RECENT_ACTIVITIES_MESSAGE, projectId);
			response.put(Constants.MESSAGE, Constants.DELETED_FOLDERS_FILES);
			return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		}
		
		
		@SuppressWarnings("unchecked")
		private void retrieveIdValues(Map<String, Object> map, List<Object> idValues) {
		    for (Map.Entry<String, Object> entry : map.entrySet()) {
		        if (entry.getKey().equals(Constants.PROJECT_DOCUMENTS_MASTER_PRIMARY_KEY)) {
		            idValues.add(entry.getValue());
		        } else if (entry.getValue() instanceof List) {
		            for (Object obj : (List<Object>) entry.getValue()) {
		                if (obj instanceof Map) {
		                    retrieveIdValues((Map<String, Object>) obj, idValues);
		                }
		            }
		        }
		    }
		}
}
