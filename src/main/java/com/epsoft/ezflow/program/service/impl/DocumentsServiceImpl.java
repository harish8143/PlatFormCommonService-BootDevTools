package com.epsoft.ezflow.program.service.impl;

import java.io.IOException;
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
import javax.jcr.Repository;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.SimpleCredentials;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.apache.jackrabbit.commons.JcrUtils;
import org.json.simple.JSONObject;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.model.FileDetails;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.model.ProjectDocumentsMaster;
//import com.epsoft.ezflow.program.model.ProjectDocumentsMaster.FileDetails;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.repository.ProjectDocumentsMasterRepo;
import com.epsoft.ezflow.program.service.DocumentsService;

@Service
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
	
	public ResponseEntity<Map<String, Object>> createFolder(List<ProjectDocumentsMaster> documentdata) throws Exception {
		ProjectDocumentsMaster projectDocumentsMasterFolder = new ProjectDocumentsMaster();
		Map<String, Object> map = new HashMap<>();
		map.put("message", "File does not exist");
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		 for (ProjectDocumentsMaster projectDocumentsMasterData : documentdata) {
		if (projectDocumentsMasterData.getDataType().toString().equalsIgnoreCase("folder")) {
			projectDocumentsMasterFolder.setLabel(projectDocumentsMasterData.getLabel());
			projectDocumentsMasterFolder.setTaskId(projectDocumentsMasterData.getTaskId());
			projectDocumentsMasterFolder.setKey(projectDocumentsMasterData.getKey());
			projectDocumentsMasterFolder.setFileSize(projectDocumentsMasterData.getFileSize());
			projectDocumentsMasterFolder.setProjectId(projectDocumentsMasterData.getProjectId());
			projectDocumentsMasterFolder.setUploadedBy(Utils.getUserIdFromContext());
			projectDocumentsMasterFolder.setUploadedDate(getCurrentTime());
			projectDocumentsMasterFolder.setDataType(projectDocumentsMasterData.getDataType());
			projectDocumentsMasterFolder.setChildId(projectDocumentsMasterData.getChildId());
			
			projectDocumentsMasterRepo.save(projectDocumentsMasterFolder);
			map.put("message", "folder Saved Successfully");
			response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		}
		else {
			List<MultipartFile> file = projectDocumentsMasterData.getFilePath();
			for (MultipartFile multipartFile : file) {
				String mimeType = multipartFile.getContentType();
				uploadFile(multipartFile, mimeType);
				ProjectDocumentsMaster projectDocumentsMaster = new ProjectDocumentsMaster();
				projectDocumentsMaster.setTaskId(projectDocumentsMasterData.getTaskId());
				projectDocumentsMaster.setKey(projectDocumentsMasterData.getKey());
				projectDocumentsMaster.setLabel(multipartFile.getOriginalFilename());
				projectDocumentsMaster.setFileSize(multipartFile.getSize());
				projectDocumentsMaster.setProjectId(projectDocumentsMasterData.getProjectId());
				projectDocumentsMaster.setUploadedBy(Utils.getUserIdFromContext());
				projectDocumentsMaster.setUploadedDate(getCurrentTime());
				projectDocumentsMaster.setDataType(projectDocumentsMasterData.getDataType());
				projectDocumentsMaster.setChildId(projectDocumentsMasterData.getChildId());
				projectDocumentsMasterRepo.save(projectDocumentsMaster);
			}
			map.put("message", "file Saved Successfully");
			response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
			}
		 }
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
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectId(Long projectId) {
		
		List<ProjectDocumentsMaster> projectDocumentsMaster = projectDocumentsMasterRepo.findByProjectId(projectId);
		return projectDocumentsMaster;

	}
	
	
	@Override
	public Map<String, Object> updateFolderName(ProjectDocumentsMaster projectDocumentsMaster) {
		Map<String, Object> map = new HashMap<>();

		Optional<ProjectDocumentsMaster> projectDocumentsMasterData = projectDocumentsMasterRepo.findById(projectDocumentsMaster.getId());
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
			map.put("folder", newProjectDocumentsMaster);
			map.put("message", "Folder Updated Successfully");
		}
		return map;
	}

	
	@Override
	public List<ProjectDocumentsMaster> fetchFoldersDataByProjectIdAndTaskId(Long projectId, Long taskId) {
		
		List<ProjectDocumentsMaster> projectDocumentsMaster = projectDocumentsMasterRepo.findByProjectIdAndTaskId(projectId, taskId);
		return projectDocumentsMaster;

	}
	
	
	@Override
	public ResponseEntity<Map<String, Object>> folderCreation(List<ProjectDocumentsMaster> projectDocumentsMaster) throws RepositoryException {

		Map<String, Object> map = new HashMap<>();
		for (ProjectDocumentsMaster projectDocumentsMasterData : projectDocumentsMaster) {
			projectDocumentsMasterData.setUploadedDate(getCurrentTime());
			projectDocumentsMasterData.setUploadedBy(Utils.getUserIdFromContext());
			projectDocumentsMasterRepo.save(projectDocumentsMasterData);
		}
		map.put("message", "Folder saved successfully");
		return new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
	}
	
	@Override
	public ResponseEntity<Map<String, Object>> deleteUploadedFileAndFolder(List<ProjectDocumentsMaster> projectDocumentsMaster)
			throws RepositoryException {

		Map<String, Object> map = new HashMap<>();
		for (ProjectDocumentsMaster projectDocumentsMasterData : projectDocumentsMaster) {
			if (projectDocumentsMasterData.getDataType().toString().equalsIgnoreCase("folder")) {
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
		map.put("message", "File or folder deleted successfully");
		return new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
	}
	
	
	@Override
	public ResponseEntity<Map<String, Object>> uploadMultipleFiles(ProjectDocumentsMaster projectDocumentsMaster)
			throws Exception {
		
		JSONObject result = new JSONObject();
		
		ProjectDocumentsMaster resultdoc = new ProjectDocumentsMaster();
		String fileids = projectDocumentsMaster.getFileUniqueIds();
		JSONParser parser = new JSONParser();
		org.json.simple.JSONArray jsonList = (org.json.simple.JSONArray) parser.parse(fileids);
		List<String> fileUniqueIds = new ArrayList<String>();
		//List<Object> fileUniqueIds1 = new ArrayList<Object>();
		jsonList.forEach(x -> {
			fileUniqueIds.add(x.toString());
		});
		int i = 0;
		Map<String, Object> map = new HashMap<>();
		map.put("message", "File does not exist");
		ResponseEntity<Map<String, Object>> response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		//         File file = new File(filesMetadata.getFilePath());
		List<MultipartFile> file = projectDocumentsMaster.getFilePath();
		//List<FileDetails> fileDetails = projectDocumentsMaster.getFileDetails();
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
			projectDocumentsMasterData.setDataType(multipartFile.getOriginalFilename());
			projectDocumentsMasterData.setChildId(projectDocumentsMaster.getChildId());
			projectDocumentsMasterData.setKey(fileUniqueIds.get(i));
			i++;
			projectDocumentsMasterRepo.save(projectDocumentsMasterData);
		}
		map.put("message", "File uploaded Successfully");
		response = new ResponseEntity<Map<String, Object>>(map, HttpStatus.OK);
		return response;
	}

}
