package com.epsoft.ezflow.program.service.impl;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import lombok.extern.log4j.Log4j2;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Initiatives;
import com.epsoft.ezflow.program.model.ProgramDetails;
import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.model.ProjectDetails;
import com.epsoft.ezflow.program.model.ProjectRecentActivities;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.Status;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.model.Users;
import com.epsoft.ezflow.program.repository.BpmnProcessInfoRepo;
import com.epsoft.ezflow.program.repository.CategoryRepository;
import com.epsoft.ezflow.program.repository.ChatRepository;
import com.epsoft.ezflow.program.repository.InitiativesRepo;
import com.epsoft.ezflow.program.repository.ProgramsRepository;
import com.epsoft.ezflow.program.repository.ProjectDocumentsMasterRepo;
import com.epsoft.ezflow.program.repository.ProjectRecentActivitiesRepo;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.ResourcesRepository;
import com.epsoft.ezflow.program.repository.StatusRepo;
import com.epsoft.ezflow.program.repository.TaskCommentsRepository;
import com.epsoft.ezflow.program.repository.TaskHistoryRepo;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.repository.UserCategoryRepo;
import com.epsoft.ezflow.program.service.ProjectService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Service
@Log4j2
@CacheConfig(cacheNames = "projectCache")
@Configuration
@RefreshScope
public class ProjectServiceImpl implements ProjectService {

	@Autowired
	ProjectsRepository projectsRepository;

	@Autowired
	ProgramsRepository programsRepository;

	@Autowired
	ResourcesRepository resourcesRepository;

	@Autowired
	TasksRepository tasksRepository;

	@Autowired
	TaskCommentsRepository taskCommentsRepo;

	@Autowired
	TaskHistoryRepo taskHistoryRepo;

	@Autowired
	UserCategoryRepo userCategoryRepo;

	@Autowired
	CategoryRepository categoryRepo;

	@Autowired
	StatusRepo statusRepo;

	@Autowired
	InitiativesRepo initiativesRepo;

	@Autowired
	HttpServletRequest request;

	@Value("${spring.kafka.bootstrap-servers}")
	private String kafkaServer;

	@Value("${kafka.topic.partitions}")
	private int topicPartitions;

	@Value("${kafka.topic.replication}")
	private short replicationFactor;

	@Value("${bps.kafka.topic.prefix}")
	private String bpsTopicName;

	@Value("${vcm.kafka.topic.prefix}")
	private String vcmTopicName;

	@Value("${vcm.process.grp.topic.prefix}")
	private String vcmProcessGrpTopicName;

	@Value("${environment}")
	String environment;

	@Value("${envusername}")
	String envusername;

	@Value("${envpassword}")
	String envpassword;

	@Value("${envdb}")
	String envdb;

	@Value("${authorization.service.role.url}")
	private String roleURL;

	@Autowired
	BpmnProcessInfoRepo bpmnProcessInfoRepo;
	
	@Autowired
	ProjectRecentActivitiesRepo projectRecentActivitiesRepo;
	
	@Autowired
	ProjectDocumentsMasterRepo projectDocumentsMasterRepo;
	
	@Autowired
	ChatRepository chatRepository;

	// @Caching(put = { @CachePut(value = "project", key = "#project.id") }, evict =
	// {
	// @CacheEvict(cacheNames = "projects", allEntries = true) })
	@Override
	public Map<String, Object> saveProject(Projects project,String timezone) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		try {
			List<Projects> projects = projectsRepository.findbyProjectName(project.getProjectName());
			if (!projects.isEmpty()) {
				response.put("errorCode", ProgramErrorCodes.PROJECT_EXISTED.getErrorCode());
				response.put("errorMessage", ProgramErrorCodes.PROJECT_EXISTED.getErrorMsg());
				return response;
			}
			project.setCreatedBy(userName);
			project.setLastModifiedBy(userName);
			project.setCreatedTimestamp(getCurrentTime());
			project.setLastModifiedTimestamp(getCurrentTime());
			project.setLastModifiedByEmail(userEmail);
			List<Resources> resources = project.getResource();
			Resources resourceOwner = new Resources();
			resourceOwner.setResource(project.getOwner());
			resources.add(resourceOwner);
			Resources resourceProcessOwner = new Resources();
			resourceProcessOwner.setResource(project.getProcessOwner());
			resources.add(resourceProcessOwner);
			if (resources != null) {
				for (Resources resource : resources) {
					resource.setCreatedTimestamp(getCurrentTime());
					resource.setAccess("Project");
					resource.setLastModifiedTimestamp(getCurrentTime());
					resource.setCreatedBy(userName);
					resource.setLastModifiedBy(userName);

				}
			}
			Projects projectId = projectsRepository.save(project);
			
			project.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(project.getCreatedTimestamp(), timezone));
			project.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(project.getLastModifiedTimestamp(), timezone));
			
			for (Resources resource : resources) {
				resource.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(resource.getCreatedTimestamp(), timezone));		
				resource.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(resource.getLastModifiedTimestamp(), timezone));
			}

			/*
			 * if(null != project.getProcess()) {
			 * bpmnProcessInfoRepo.updateProjectOwner(project.getCreatedBy(),
			 * Long.parseLong(project.getProcess())); }
			 */
			try {
				// topic creation
				Properties config = new Properties();
				config.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServer);
				AdminClient admin = AdminClient.create(config);
				// creating new topic- params: 1.topic_name 2.partitions 3.ReplicationFactor
				admin.createTopics(Arrays.asList(
						new NewTopic(project.getProjectName() + bpsTopicName, topicPartitions, replicationFactor),
						new NewTopic(project.getProjectName() + vcmTopicName, topicPartitions, replicationFactor),
						new NewTopic(project.getProjectName() + vcmProcessGrpTopicName, topicPartitions,
								replicationFactor)));
			} catch (Exception e) {
				// e.printStackTrace();
				log.error("Error creating Kafka Topics " + e.getMessage());
				response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			}
			response.put("project", projectId);
			response.put(Constants.MESSAGE, Constants.PROJECT_CREATED);
		} catch (Exception e) {
			// e.printStackTrace();
			log.error("There is an error while creating program " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;

		}
		return response;
	}

	@Override
	public int verifyUserRoleToCreateNewProject() {
		log.info("START : Verifying User Role to add new Projects");
		String userId = Utils.getUserIdFromContext();
		String userName = Utils.getUserName();

		String token = request.getHeader("Authorization").replace("Bearer ", "");
		String authKey = request.getHeader("authKey");
		// String url =
		// "http://authdev.epsoftinc.in/authorizationservice/api/v1/user/role/userId/"+userId;
		String url = roleURL + userId;

		RestTemplate restTemplate = new RestTemplate();
		HttpHeaders headers = new HttpHeaders();
		headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
		headers.setBearerAuth(token);
		headers.set("authKey", authKey);

		UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
		org.springframework.http.HttpEntity<?> entity = new org.springframework.http.HttpEntity<>(headers);
		String uri = builder.build().encode().toString();
		uri = uri.replace("%20", " ");
		org.springframework.http.HttpEntity<String> response = restTemplate.exchange(uri, HttpMethod.GET, entity,
				String.class);

		JSONObject objJsonObject = new JSONObject(response.getBody().toString());
		JSONArray jsonArray = (JSONArray) objJsonObject.get("message");
		String userRole = null;
		for (Object o : jsonArray) {
			JSONObject jsonLineItem = (JSONObject) o;
			userRole = jsonLineItem.getString("displayName");
		}

		int userProjectCount = 0;
		if (userRole !=null && userRole.contains("User")) {
			userProjectCount = projectsRepository.getCreatedProjectCount(userName);
		}
		return userProjectCount;
	}

	// @Caching(put = { @CachePut(value = "project", key = "#projects.id") }, evict
	// = {
	// @CacheEvict(cacheNames = "projects", allEntries = true) })
	@Override
	public Map<String, Object> updateProject(Projects projects) {
		Map<String, Object> map = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		List<ProjectRecentActivities> list = new ArrayList<ProjectRecentActivities>();
		if (projects.getType().equalsIgnoreCase("project")) {
			Optional<Projects> project = projectsRepository.findById(projects.getId());
			Optional<Projects> projectData = projectsRepository.findById(projects.getId());
			if (project.isPresent()&& projectData.isPresent()) {
				Projects newProject = project.get();
				if (projects.getProjectName() != null && !projectData.get().getProjectName().equals(projects.getProjectName())) {
					List<Projects> projectsDataByName = projectsRepository.fetchByProjectName(projects.getProjectName());
					if (!projectsDataByName.isEmpty()) {
						map.put("errorCode", ProgramErrorCodes.PROJECT_EXISTED.getErrorCode());
						map.put("errorMessage", ProgramErrorCodes.PROJECT_EXISTED.getErrorMsg());
						return map;
					}
				}		
				newProject.setProjectName(projects.getProjectName());
				newProject.setInitiatives(projects.getInitiatives());
				/*
				 * if(!newProject.getProcess().equalsIgnoreCase(projects.getProcess())) {
				 * bpmnProcessInfoRepo.updateProjectOwner(null,
				 * Long.parseLong(newProject.getProcess())); }
				 */
				newProject.setProcessOwner(projects.getProcessOwner());
				newProject.setProcess(projects.getProcess());
				newProject.setProjectPercentage(projects.getProjectPercentage());
				newProject.setProjectPurpose(projects.getProjectPurpose());
				newProject.setProjectHealth(projects.getProjectHealth());
				newProject.setOwner(projects.getOwner());
				newProject.setEffortsSpent(projects.getEffortsSpent());
				newProject.setPriority(projects.getPriority());
				newProject.setAccess(projects.getAccess());
				newProject.setResources(projects.getResources());
				newProject.setMapValueChain(projects.getMapValueChain());
				newProject.setMeasurableMetrics(projects.getMeasurableMetrics());
				newProject.setStatus(projects.getStatus());
				newProject.setStartDate(projects.getStartDate());
				newProject.setEndDate(projects.getEndDate());
				newProject.setLastModifiedBy(userName);
				newProject.setLastModifiedTimestamp(getCurrentTime());
				newProject.setLastModifiedByEmail(userEmail);
				newProject.setCorrelationID(projects.getCorrelationID());
				// newProject.setLastUpdatedDate(new Date());
				projectsRepository.save(newProject);
				/*
				 * if(null != newProject.getProcess()) {
				 * bpmnProcessInfoRepo.updateProjectOwner(newProject.getCreatedBy(),
				 * Long.parseLong(newProject.getProcess())); }
				 */
				
				List<Resources> listOfResources = resourcesRepository.findResourcesByProjectId(projects.getId());		
				List<String> resourceList = new ArrayList<>();
				listOfResources.forEach(x -> {
					resourceList.add(x.getResource());
				});
				if(!(resourceList.contains(projects.getProcessOwner()))){
					Resources resource = new Resources();
					resource.setProjectId(projects.getId());
					resource.setResource(projects.getProcessOwner());
					resource.setCreatedTimestamp(getCurrentTime());
					resource.setAccess("Project");
					resource.setLastModifiedTimestamp(getCurrentTime());
					resource.setCreatedBy(userName);
					resource.setLastModifiedBy(userName);
					resourcesRepository.save(resource);			
				}
				
				if (projects.getProjectPurpose() != null && !projectData.get().getProjectPurpose().equals(projects.getProjectPurpose())) {
					ProjectRecentActivities projectDescription = new ProjectRecentActivities();
					String message = "Updated the project description";
					projectDescription.setProjectId(projects.getId());
					projectDescription.setActivity(message);
					projectDescription.setLastModifiedByEmail(userEmail);
					projectDescription.setLastModifiedUsername(userName);
					projectDescription.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectDescription);
				}				
				if (projects.getProjectName() != null && !projectData.get().getProjectName().equals(projects.getProjectName())) {
					ProjectRecentActivities projectName = new ProjectRecentActivities();
					String message = "Updated the project name from "+projectData.get().getProjectName()+" to "+projects.getProjectName();
					projectName.setProjectId(projects.getId());
					projectName.setActivity(message);
					projectName.setLastModifiedByEmail(userEmail);
					projectName.setLastModifiedUsername(userName);
					projectName.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectName);
				}
				if (projects.getProcessOwner() != null && !projectData.get().getProcessOwner().equals(projects.getProcessOwner())) {
					ProjectRecentActivities projectProcessOwner = new ProjectRecentActivities();
					String message = "Updated the process owner";
					projectProcessOwner.setProjectId(projects.getId());
					projectProcessOwner.setActivity(message);
					projectProcessOwner.setLastModifiedByEmail(userEmail);
					projectProcessOwner.setLastModifiedUsername(userName);
					projectProcessOwner.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectProcessOwner);
				}				
				if (projects.getMapValueChain() != null && !projectData.get().getMapValueChain().equals(projects.getMapValueChain())) {
					ProjectRecentActivities projectDepartment = new ProjectRecentActivities();
					String message = "Updated the project department from "+projectData.get().getMapValueChain()+" to "+projects.getMapValueChain();
					projectDepartment.setProjectId(projects.getId());
					projectDepartment.setActivity(message);
					projectDepartment.setLastModifiedByEmail(userEmail);
					projectDepartment.setLastModifiedUsername(userName);
					projectDepartment.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectDepartment);
				}				
				if (projects.getStatus() != null && !projectData.get().getStatus().equals(projects.getStatus())) {
					ProjectRecentActivities projectStatus = new ProjectRecentActivities();
					String message = "Updated the project status from "+projectData.get().getStatus()+ " to "+projects.getStatus();
					projectStatus.setProjectId(projects.getId());
					projectStatus.setActivity(message);
					projectStatus.setLastModifiedByEmail(userEmail);
					projectStatus.setLastModifiedUsername(userName);
					projectStatus.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectStatus);
				}		
				if (projects.getPriority() != null && !projectData.get().getPriority().equals(projects.getPriority())) {
					ProjectRecentActivities projectPriority = new ProjectRecentActivities();
					String message = "Updated the project priority from "+projectData.get().getPriority()+" to "+projects.getPriority();
					projectPriority.setProjectId(projects.getId());
					projectPriority.setActivity(message);
					projectPriority.setLastModifiedByEmail(userEmail);
					projectPriority.setLastModifiedUsername(userName);
					projectPriority.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectPriority);
				}

				if (projects.getProjectPercentage() != 0 && !projectData.get().getProjectPercentage().equals(projects.getProjectPercentage()))  {
					ProjectRecentActivities projectPercentage = new ProjectRecentActivities();
					String message = "Updated the project percentage from "+projectData.get().getProjectPercentage()+"% to "+projects.getProjectPercentage()+"%";
					projectPercentage.setProjectId(projects.getId());
					projectPercentage.setActivity(message);
					projectPercentage.setLastModifiedByEmail(userEmail);
					projectPercentage.setLastModifiedUsername(userName);
					projectPercentage.setLastModifiedTimestamp(getCurrentTime());
					list.add(projectPercentage);
				}
//				if (projects.getProjectPercentage() != 0 && projectData.get().getProjectPercentage()!=(projects.getProjectPercentage())) {
//					ProjectRecentActivities projectPercentage = new ProjectRecentActivities();
//					String message = "Updated the project percentage from "+projectData.get().getProjectPercentage()+"% to "+projects.getProjectPercentage()+"%";
//					projectPercentage.setProjectId(projects.getId());
//					projectPercentage.setActivity(message);
//					projectPercentage.setLastModifiedByEmail(userEmail);
//					projectPercentage.setLastModifiedUsername(userName);
//					projectPercentage.setLastModifiedTimestamp(getCurrentTime());
//					list.add(projectPercentage);
//				}

				for (ProjectRecentActivities projectRecentActivities : list) {
					projectRecentActivitiesRepo.save(projectRecentActivities);
				}

				map.put("project", newProject);
				map.put("message", "Project Updated Successfully");
			}
		} else if (projects.getType().equalsIgnoreCase("program")) {
			Optional<Programs> program = programsRepository.findById(projects.getId());

			if (program.get() != null) {
				Programs newProgram = program.get();
				newProgram.setInitiatives(projects.getInitiatives());
				newProgram.setProcess(projects.getProcess());
				newProgram.setProgramName(projects.getProgramName());
				newProgram.setDescription(projects.getDescription());
				newProgram.setProgramHealth(projects.getProgramHealth());
				newProgram.setPurpose(projects.getProgramPurpose());
				newProgram.setprogramValueChain(projects.getProgramValueChain());
				newProgram.setEffortsSpent(projects.getEffortsSpent());
				newProgram.setprogramValueChain(projects.getProgramValueChain());
				newProgram.setOwner(projects.getOwner());
				newProgram.setPriority(projects.getPriority());
				newProgram.setAccess(projects.getAccess());
				newProgram.setMeasurableMetrics(projects.getMeasurableMetrics());
				newProgram.setLastModifiedBy(userName);
				newProgram.setStatus(projects.getStatus());
				newProgram.setLastModifiedTimestamp(getCurrentTime());
				// newProgram.setLastUpdatedDate(new Date());
				programsRepository.save(newProgram);
				map.put("message", "Program Updated Successfully");
			}
		}
		return map;
	}
	
	//Project Status
	
		public List<HashMap<String, Integer>> getQuickSnapshots(Long projectId) {

			List<HashMap<String, Integer>> response = new ArrayList<>();
			HashMap<String, Integer> map = new HashMap<>();
				List<Integer> activeTasks = projectsRepository.findByStatusActive(projectId);
				map.put("ActiveTask", activeTasks.size());
				List<Integer> completedTasks = projectsRepository.findByStatusCompleted(projectId);
				map.put("CompletedTask", completedTasks.size());
				List<Integer> delayedTasks = projectsRepository.findByStatusDelayedTask(projectId);
				map.put("DelayedTask", delayedTasks.size());
				List<Integer> Documents = projectsRepository.findCountByUploadedDocuments(projectId);
				map.put("Documents", Documents.size());
				List<Integer> usersOnboarded = projectsRepository.findByUsersOnboarded(projectId);
				map.put("UsersOnboarded", usersOnboarded.size());
				Integer foldersCountByProject = projectsRepository.getFoldersCountByProject(projectId);
				map.put("Folders", foldersCountByProject);
				response.add(map);
			return response;
		}

	@Override
	public List<Object> fetchAllByDept(String timezone, String roles, String name, String email) {
		List<Object> list = new ArrayList<>();
		List<Projects> projects = new ArrayList();
		List<Programs> programs = new ArrayList();

		List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());

		//List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
		List<String> processNames = bpmnProcessInfoRepo.getProcessNames();

		if (roles != null && roles.contains("Process Owner")) {
			// List<Object> project = new ArrayList();
			// List<ProjectDetails> prjList = new ArrayList<ProjectDetails>();

			/*
			 * project = projectsRepository.getPrjDetails(name, email, processNames);
			 * 
			 * ProjectDetails details = new ProjectDetails(); for(int
			 * i=0;i<project.size();i++) { details.setType("Project");
			 * details.setProjectName(""+((Object[])project.get(i))[0]);
			 * details.setId(Long.parseLong(""+((Object[])project.get(i))[1]));
			 * details.setAccess(""+((Object[])project.get(i))[2]);
			 * details.setInitiatives(""+((Object[])project.get(i))[3]);
			 * details.setProcess(""+((Object[])project.get(i))[4]);
			 * details.setOwner(""+((Object[])project.get(i))[5]);
			 * details.setStatus(""+((Object[])project.get(i))[6]);
			 * details.setPriority(""+((Object[])project.get(i))[7]);
			 * if(((Object[])project.get(i))[8]==null) { details.setCreatedBy("-"); }else {
			 * details.setCreatedBy(""+((Object[])project.get(i))[8]); }
			 * details.setResource(""+((Object[])project.get(i))[9]);
			 * details.setMapValueChain(""+((Object[])project.get(i))[10]);
			 * details.setMeasurableMetrics(""+((Object[])project.get(i))[11]);
			 * details.setStartDate(""+((Object[])project.get(i))[12]);
			 * details.setEndDate(""+((Object[])project.get(i))[13]); prjList.add(details);
			 * }
			 */

			projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email, processNames);
			// Sort projects list by id in descending order
			Collections.sort(projects, Comparator.comparingLong(Projects::getId).reversed());
			projects.forEach(x -> {	
				if(x.getLastModifiedByEmail() == null && x.getLastModifiedBy()== null) {
					x.setLastModifiedName(x.getCreatedBy());
				}
				else if(x.getLastModifiedByEmail() == null) {
					x.setLastModifiedName(x.getLastModifiedBy());
				}
				else {
					JdbcTemplate jdbcTemplate = new JdbcTemplate();
					jdbcTemplate.setDataSource(getDatasoureConfig());
					String lastModifiedByEmail = x.getLastModifiedByEmail();
					String query= "select first_name, last_name from public.users WHERE tenant_id = '" + Utils.getTenantId() + "' and user_id = ?";
					Map<String, Object> lastModifiedUserName = jdbcTemplate.queryForMap(query, lastModifiedByEmail);
					String firstName = (String) lastModifiedUserName.get("first_name");
					String lastName = (String) lastModifiedUserName.get("last_name");
					String lastModifiedFullName = firstName+" "+lastName;
					x.setLastModifiedName(lastModifiedFullName);
				}
				long processId = Long.parseLong(x.getProcess());
				String processName = bpmnProcessInfoRepo.getProcessNameById(processId);
				Integer version = bpmnProcessInfoRepo.getVersionById(processId);
				String processNameWithVersion = processName+" (V1."+version+")";
				x.setProcessName(processNameWithVersion);
				
				x.setResource(null);
				x.setResources(null);
				x.setTasks(null);
				if (x.getProgram() != null)
					x.setType("Project");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});

			programs = programsRepository.findByNameAndProcess(name, processNames);
			// Sort programs list by id in descending order
			Collections.sort(programs, Comparator.comparingLong(Programs::getId).reversed());
			programs.forEach(x -> {
				x.setProject(null);
				x.setExistingprojects(null);

				x.setType("Program");
			});
			// -- optimizing it to comment unwanted fields, need to remove it in future

			
			  programs.forEach(x -> { x.setType("Program"); try {
			  x.setLastModifiedTimestamp(
			  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
			  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
			  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
			  e.printStackTrace(); log.error("Error occured while converting timestamp " +
			  e.getMessage()); }
			  
			  });
			 
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);

			return list;
		} else if (roles != null && (roles.contains("Process Architect") || roles.contains("User"))) {

			projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			// Sort projects list by id in descending order
			Collections.sort(projects, Comparator.comparingLong(Projects::getId).reversed());
			projects.forEach(x -> {
				if(x.getLastModifiedByEmail() == null && x.getLastModifiedBy()== null) {
					x.setLastModifiedName(x.getCreatedBy());
				}
				else if(x.getLastModifiedByEmail() == null) {
					x.setLastModifiedName(x.getLastModifiedBy());
				}
				else {
					JdbcTemplate jdbcTemplate = new JdbcTemplate();
					jdbcTemplate.setDataSource(getDatasoureConfig());
					String lastModifiedByEmail = x.getLastModifiedByEmail();
					String query= "select first_name, last_name from public.users WHERE tenant_id = '" + Utils.getTenantId() + "' and user_id = ?";
					Map<String, Object> lastModifiedUserName = jdbcTemplate.queryForMap(query, lastModifiedByEmail);
					String firstName = (String) lastModifiedUserName.get("first_name");
					String lastName = (String) lastModifiedUserName.get("last_name");
					String lastModifiedFullName = firstName+" "+lastName;
					x.setLastModifiedName(lastModifiedFullName);
				}
				long processId = Long.parseLong(x.getProcess());
				String processName = bpmnProcessInfoRepo.getProcessNameById(processId);
				Integer version = bpmnProcessInfoRepo.getVersionById(processId);
				String processNameWithVersion = processName+" (V1."+version+")";
				x.setProcessName(processNameWithVersion);

				if (x.getProgram() != null)
					x.setType("Project");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});
			programs = programsRepository.findByNameAndProcess(name, processNames);
			// Sort programs list by id in descending order
			Collections.sort(programs, Comparator.comparingLong(Programs::getId).reversed());
			programs.forEach(x -> {
				x.setType("Program");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);

			return list;

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			// List<Object> list = new ArrayList<>();
			projects = projectsRepository.findByResourceAndCategory(email, processNames);
			// Sort projects list by id in descending order
			Collections.sort(projects, Comparator.comparingLong(Projects::getId).reversed());
			projects.forEach(x -> {
				if(x.getLastModifiedByEmail() == null && x.getLastModifiedBy()== null) {
					x.setLastModifiedName(x.getCreatedBy());
				}
				else if(x.getLastModifiedByEmail() == null) {
					x.setLastModifiedName(x.getLastModifiedBy());
				}
				else {
					JdbcTemplate jdbcTemplate = new JdbcTemplate();
					jdbcTemplate.setDataSource(getDatasoureConfig());
					String lastModifiedByEmail = x.getLastModifiedByEmail();
					String query= "select first_name, last_name from public.users WHERE tenant_id = '" + Utils.getTenantId() + "' and user_id = ?";
					Map<String, Object> lastModifiedUserName = jdbcTemplate.queryForMap(query, lastModifiedByEmail);
					String firstName = (String) lastModifiedUserName.get("first_name");
					String lastName = (String) lastModifiedUserName.get("last_name");
					String lastModifiedFullName = firstName+" "+lastName;
					x.setLastModifiedName(lastModifiedFullName);
				}
				long processId = Long.parseLong(x.getProcess());
				String processName = bpmnProcessInfoRepo.getProcessNameById(processId);
				Integer version = bpmnProcessInfoRepo.getVersionById(processId);
				String processNameWithVersion = processName+" (V1."+version+")";
				x.setProcessName(processNameWithVersion);

				if (x.getProgram() != null)
					x.setType("Project");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});
			// list.add(projects);
			programs = programsRepository.findByNameAndProcess("NA", processNames);
			// Sort programs list by id in descending order
			Collections.sort(programs, Comparator.comparingLong(Programs::getId).reversed());
			programs.forEach(x -> {
				x.setType("Program");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);
			return list;
		}

		else if (roles.contains("System Admin")) {
			projects = projectsRepository.findAll();
			// Sort projects list by id in descending order
			Collections.sort(projects, Comparator.comparingLong(Projects::getId).reversed());
			projects.forEach(x -> {
				if(x.getLastModifiedByEmail() == null && x.getLastModifiedBy()== null) {
					x.setLastModifiedName(x.getCreatedBy());
				}
				else if(x.getLastModifiedByEmail() == null) {
					x.setLastModifiedName(x.getLastModifiedBy());
				}
				else {
					JdbcTemplate jdbcTemplate = new JdbcTemplate();
					jdbcTemplate.setDataSource(getDatasoureConfig());
					String lastModifiedByEmail = x.getLastModifiedByEmail();
					String query= "select first_name, last_name from public.users WHERE tenant_id = '" + Utils.getTenantId() + "' and user_id = ?";
					Map<String, Object> lastModifiedUserName = jdbcTemplate.queryForMap(query, lastModifiedByEmail);
					String firstName = (String) lastModifiedUserName.get("first_name");
					String lastName = (String) lastModifiedUserName.get("last_name");
					String lastModifiedFullName = firstName+" "+lastName;
					x.setLastModifiedName(lastModifiedFullName);
				}
				long processId = Long.parseLong(x.getProcess());
				String processName = bpmnProcessInfoRepo.getProcessNameById(processId);
				Integer version = bpmnProcessInfoRepo.getVersionById(processId);
				String processNameWithVersion = processName+" (V1."+version+")";
				x.setProcessName(processNameWithVersion);

				x.setResource(null);
				x.setResources(null);
				x.setTasks(null);
				if (x.getProgram() != null)
					x.setType("Project");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});
			programs = programsRepository.findAll();
			// Sort programs list by id in descending order
			Collections.sort(programs, Comparator.comparingLong(Programs::getId).reversed());
			programs.forEach(x -> {
				x.setProject(null);
				x.setExistingprojects(null);
				x.setType("Program");
				
				  try { x.setLastModifiedTimestamp(
				  TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
				  x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.
				  getCreatedTimestamp(), timezone)); } catch (Exception e) { //
				  e.printStackTrace(); log.error("Error occured while converting timestamp " +
				  e.getMessage()); }
				 

			});
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);

			return list;
		} else {
			list.add(programs);
			list.add(1, projects);
			return list;
		}

		// return null;
	}

	// @Cacheable(cacheNames = "projects")
	@Override
	public List<Object> fetchAll(String timezone, String roles, String name, String email) {
		List<Object> list = new ArrayList<>();
		List<Projects> projects = new ArrayList();
		List<Programs> programs = new ArrayList();

		if (roles != null && (roles.contains("Process Owner") || roles.contains("Process Architect"))) {
			projects = projectsRepository.findByNameAndResource(name, email);
			projects.forEach(x -> {
				if (x.getProgram() != null)
					x.setType("Project");
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					// e.printStackTrace();
					log.error("Error occured while converting timestamp " + e.getMessage());
				}

			});
			programs = programsRepository.findByName(name);
			programs.forEach(x -> {
				x.setType("Program");
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					// e.printStackTrace();
					log.error("Error occured while converting timestamp " + e.getMessage());
				}

			});
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);

			return list;
		} else if (roles.contains("RPA Developer") || roles.contains("Process Analyst")) {
			// List<Object> list = new ArrayList<>();
			projects = projectsRepository.findByNameAndResource("NA", email);
			projects.forEach(x -> {
				if (x.getProgram() != null)
					x.setType("Project");
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					// e.printStackTrace();
					log.error("Error occured while converting timestamp " + e.getMessage());
				}

			});
			// list.add(projects);
			programs = programsRepository.findByName("NA");
			programs.forEach(x -> {
				x.setType("Program");
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					// e.printStackTrace();
					log.error("Error occured while converting timestamp " + e.getMessage());
				}

			});
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);
			return list;
		}

		else if (roles.contains("System Admin")) {
			projects = projectsRepository.findAll();
			projects.forEach(x -> {
				if (x.getProgram() != null)
					x.setType("Project");
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					// e.printStackTrace();
					log.error("Error occured while converting timestamp " + e.getMessage());
				}

			});
			programs = programsRepository.findAll();
			programs.forEach(x -> {
				x.setType("Program");
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					// e.printStackTrace();
					log.error("Error occured while converting timestamp " + e.getMessage());
				}

			});
			// List<Object> list = new ArrayList<>();
			list.add(programs);
			list.add(1, projects);

			return list;
		} else {
			list.add(programs);
			list.add(1, projects);
			return list;
		}

		// return null;
	}

	@CacheEvict(cacheNames = "projects", allEntries = true)
	@Override
	public Map<String, Object> deleteProject(List<Projects> projects) {

		Map<String, Object> map = new HashMap<>();
		try {
			for (Projects project : projects) {
				if (project.getType().equalsIgnoreCase("project")) {
					Optional<Projects> projectData = projectsRepository.findById(project.getId());
					 if (projectData.isPresent()) {
					String projectStatus = projectData.get().getStatus();
					if (projectStatus.equalsIgnoreCase("New") || projectStatus.equalsIgnoreCase("Pipeline")
							|| projectStatus.equalsIgnoreCase("Discarded")) {
						resourcesRepository.deleteByProjectId(project.getId());
						List<Tasks> tasksList = tasksRepository.findByProjectId(project.getId());
						List<Long> taskId = tasksList.stream().map(x -> x.getId()).collect(Collectors.toList());
						for (Long id : taskId) {
							taskCommentsRepo.deleteByTaskId(id);
							taskHistoryRepo.deleteByTaskId(id);
						}
						tasksRepository.deleteByProjectId(project.getId());
						projectRecentActivitiesRepo.deleteByProjectId(project.getId());
						chatRepository.deleteByProjectId(project.getId());
						projectDocumentsMasterRepo.deleteByProjectId(project.getId());
						projectsRepository.deleteByProjectId(project.getId());

						map.put("message", "Project Deleted Successfully");
					} else {
						map.put("warningMessage", "Project can't be deleted with status " + projectStatus);
					}
					}
					 else
					 {
					     map.put("warningMessage", "Project with ID " + project.getId() + " not found");
					 }
				} else if (project.getType().equalsIgnoreCase("program")) {
					List<Projects> projectsInfo = projectsRepository.findByProgramId(project.getId());
					Optional<Programs> programData = programsRepository.findById(project.getId());
					String programStatus = programData.get().getStatus();
					if (projectsInfo.isEmpty() && programStatus.equalsIgnoreCase("New")
							|| programStatus.equalsIgnoreCase("Pipeline")) {
						programsRepository.deleteById(project.getId());
						map.put("message", "Program Deleted Successfully");
					} else {
						map.put("warningMessage", "Program can't be deleted with status " + programStatus
								+ " or already projects assigned");
					}
				}
			}
		} catch (Exception e) {
			// e.printStackTrace();
			log.error("Error occured while deleting program " + e.getMessage());
			map.put("errorMessage", "Failed to delete");
		}
		return map;
	}

//	@Cacheable(cacheNames = "projects", key = "#id", unless = "#result == null")
	@Override
	public List<Projects> fetchAllByProgramId(Long programId, String timezone) throws Exception {

		List<Projects> projects = projectsRepository.findByProgramId(programId);

		for (Projects project : projects) {
			project.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(project.getCreatedTimestamp(), timezone));
			project.setLastModifiedTimestamp(
					TimezoneConverter.getLocalDateTime(project.getLastModifiedTimestamp(), timezone));

		}

		return projects;
	}

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

	@Override
	public Projects fetchResourcesByProjectId(Long projectId,String timezone) throws Exception {

		Projects project = projectsRepository.findProjectById(projectId);
		project.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(project.getCreatedTimestamp(), timezone));
		project.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(project.getLastModifiedTimestamp(), timezone));
		List<Resources> resources = project.getResource();
		for (Resources resource : resources) {
			resource.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(resource.getCreatedTimestamp(), timezone));		
			resource.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(resource.getLastModifiedTimestamp(), timezone));
		}


		return project;
	}

	@Override
	public Map<String, Object> updateResources(Projects projects) {

		Map<String, Object> response = new HashMap<>();

		try {
			Long projectId = projects.getId();
			List<String> resources = new ArrayList<String>();
			resources = projects.getResources();
			String access = projects.getAccess();
			response = addResourceToProject(projectId, resources, access);
		} catch (Exception e) {
			// e.printStackTrace();
			log.error("There is an error while adding resource to  project " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.RESOURCE_FAILED.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.RESOURCE_FAILED.getErrorMsg());
			return response;

		}
		return response;
	}

	private Map<String, Object> addResourceToProject(Long projectId, List<String> resources, String access) {
		Map<String, Object> response = new HashMap<>();
		log.debug("Adding Resources to Project By Id : " + projectId);
		try {
			String userName = Utils.getUserName();
			String userEmail = Utils.getUserIdFromContext();
			List<ProjectRecentActivities> list = new ArrayList<ProjectRecentActivities>();
			List<Resources> resourceData = resourcesRepository.findByProjectId(projectId);
			String projectName = projectsRepository.findProjectName(projectId);
			List<String> existingResources = new ArrayList<String>();
			for (Resources resource : resourceData) {
				existingResources.add(resource.getResource());
			}
			String resourceList = String.join(", ", existingResources);
			List<String> addedResources = new ArrayList<String>();

			for (String resource : resources) {
				if (!resourceList.contains(resource)) {
					Resources saveResource = new Resources();
					saveResource.setProjectId(projectId);
					saveResource.setAccess(access);
					saveResource.setResource(resource);
					saveResource.setCreatedBy(userName);
					saveResource.setLastModifiedBy(userName);
					saveResource.setCreatedTimestamp(getCurrentTime());
					saveResource.setLastModifiedTimestamp(getCurrentTime());
					resourcesRepository.save(saveResource);
					addedResources.add(resource);
					log.debug("Added " + resource + "to Project : " + projectId);
				} else {
					log.debug("Resource " + resource + " already added to Project : " + projectId);
				}

			}
			
			if(!addedResources.isEmpty()) {	
				ProjectRecentActivities onboardUsers = new ProjectRecentActivities();
				if(addedResources.size()==1) {
					String message = "User onboarded";
					onboardUsers.setActivity(message);
				}
				else {
					String message = "Users onboarded";
					onboardUsers.setActivity(message);
				}
				onboardUsers.setProjectId(projectId);
				onboardUsers.setLastModifiedByEmail(userEmail);
				onboardUsers.setLastModifiedUsername(userName);
				onboardUsers.setLastModifiedTimestamp(getCurrentTime());
				list.add(onboardUsers);
			}		
			for (ProjectRecentActivities projectRecentActivities : list) {
				projectRecentActivitiesRepo.save(projectRecentActivities);
			}

			response.put(Constants.MESSAGE, Constants.RESOURCE_ADDED);
			response.put("status", "Resource Added Successfully");
			log.debug("Added " + addedResources + " to Project Sucessfully..!!");

		} catch (Exception e) {
			// e.printStackTrace();
			log.error("There is an error while adding resource to  project " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.RESOURCE_FAILED.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.RESOURCE_FAILED.getErrorMsg());
			return response;

		}

		return response;
	}

	@Override
	public List<Projects> getProjectsOld(String timezone) {
		List<Projects> projects = new ArrayList<>();

		try {
			projects = projectsRepository.getUnassignedProjects();

		} catch (Exception e) {
			// e.printStackTrace();
			log.error("There is an error while adding resource to  project " + e.getMessage());

		}

		return projects;
	}

	@Override
	public List<Projects> getProjects(String timezone, String roles, String name, String email) {
		List<Projects> projects = new ArrayList<>();

		List<String> userids = userCategoryRepo.getUsersByCategoryId(Utils.getDepartments());

		try {
			// projects = projectsRepository.getUnassignedProjectsByUserInDept(userids);
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());

			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);

			if (roles != null && roles.contains("Process Owner")) {
				projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email, processNames)
						.stream().filter(x -> x.getProgram() == null).collect(Collectors.toList());

				return projects;
			} else if (roles != null && (roles.contains("Process Architect") || roles.contains("User"))) {

				projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames).stream()
						.filter(x -> x.getProgram() == null).collect(Collectors.toList());

				return projects;

			} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {

				projects = projectsRepository.findByResourceAndCategory(email, processNames).stream()
						.filter(x -> x.getProgram() == null).collect(Collectors.toList());

				return projects;
			}

			else if (roles.contains("System Admin")) {
				projects = projectsRepository.getUnassignedProjectsByUserInDept(userids);

				return projects;
			} else {

				return projects;
			}

		} catch (Exception e) {
			// e.printStackTrace();
			log.error("There is an error while adding resource to  project " + e.getMessage());

		}

		return projects;
	}

	@Override
	public Map<String, Object> saveProjectToProgram(Projects project, Long programId) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		try {
			List<Projects> projects = projectsRepository.findbyProjectName(project.getProjectName());
			if (!projects.isEmpty()) {
				response.put("errorCode", ProgramErrorCodes.PROJECT_EXISTED.getErrorCode());
				response.put("errorMessage", ProgramErrorCodes.PROJECT_EXISTED.getErrorMsg());
				return response;
			}
			project.setCreatedBy(userName);
			// project.setLastModifiedBy(userName);
			project.setCreatedTimestamp(getCurrentTime());
			// project.setLastModifiedTimestamp(getCurrentTime());
			Projects projectId = projectsRepository.save(project);
			Long Id = projectId.getId();
			projectsRepository.addProjectToProgramById(programId, Id);
			response.put(Constants.MESSAGE, Constants.PROJECT_ADDED);
			response.put("status", "Project Added Successfully");
			log.debug(response);
		} catch (Exception e) {
			// e.printStackTrace();
			log.error("There is an error while creating Project " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;

		}
		log.info(response);
		return response;
	}

	@Override
	public Map<String, Object> deleteResourceByProjectId(Long projectId, String resource) {
		Map<String, Object> response = new HashMap<>();
		Optional<Projects> project = projectsRepository.findById(projectId);
		 if (project.isPresent()) {
		String owner = project.get().getOwner();
		Resources resources = resourcesRepository.findByProjectId(projectId, resource);
		if (resources != null) {
			resourcesRepository.deleteResourceByProjectId(projectId, resource);
			tasksRepository.updateResourceByProjectId(projectId, resource, owner);
			response.put(Constants.MESSAGE, "Resource Deleted Successfully");
		} else {
			response.put(Constants.MESSAGE, "Resource not found");
		}
		}
		 else
		 {
		     response.put(Constants.MESSAGE, "Project not found");
		 }
		return response;
	}

	/**
	 * @param List<Resources> this method for multi - delete resources
	 */
	@Override
	public Map<String, Object> deleteResourcesByProjectAndResource(List<Resources> resources) {
		// TODO Auto-generated method stub
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		List<ProjectRecentActivities> list = new ArrayList<ProjectRecentActivities>();
		Long projectId = null;
		for (Resources resource : resources) {
			Optional<Projects> project = projectsRepository.findById(resource.getProjectId());
			if (project.isPresent()) {
			String owner = project.get().getOwner();
			Resources res = resourcesRepository.findByProjectId(resource.getProjectId(), resource.getResource());
			if (res != null) {
				resourcesRepository.deleteResourceByProjectId(resource.getProjectId(), resource.getResource());
				tasksRepository.updateResourceByProjectId(resource.getProjectId(), resource.getResource(), owner);
				projectId = resource.getProjectId();
				response.put(Constants.MESSAGE, "Resource Deleted Successfully");
			} else {
				response.put(Constants.MESSAGE, "Resource not found");
			}
			}
			else
			{
			    response.put(Constants.MESSAGE, "Project not found");
			}
		}
		if(projectId != null) {	
			String projectName = projectsRepository.fetchProjectName(projectId);
			ProjectRecentActivities deleteResources = new ProjectRecentActivities();
			String message = "User deleted from this project";
			deleteResources.setProjectId(projectId);
			deleteResources.setActivity(message);
			deleteResources.setLastModifiedByEmail(userEmail);
			deleteResources.setLastModifiedUsername(userName);
			deleteResources.setLastModifiedTimestamp(getCurrentTime());
			list.add(deleteResources);
		}	
		for (ProjectRecentActivities projectRecentActivities : list) {
			projectRecentActivitiesRepo.save(projectRecentActivities);
		}

		return response;
	}

	/**
	 * this method used for fetch all available status
	 */
	@Override
	public List<Status> fetchAllStatus() {
		List<Status> list = statusRepo.findAll();
		return list;
	}

	@Override
	public Map<String, Object> addProjectToexistingProgram(Long programId, List<Long> projectids) {
		Map<String, Object> response = new HashMap<>();
		for (Long projectId : projectids) {
			try {
				Projects projects = projectsRepository.findProjectById(projectId);
				if (projects != null) {
					projectsRepository.addProjectToProgramById(programId, projectId);
					response.put(Constants.MESSAGE, Constants.PROJECT_ADDED);
					response.put("status", "Project Added Successfully");
				}

			} catch (Exception e) {
				// e.printStackTrace();
				log.error("There is an error while linking Project to program " + e.getMessage());
				response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
				response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			}
		}
		return response;

	}

	@Override
	public List<Users> getAllUsersByDept() {
		log.info("getAllUsersByDept : method started ");
		List<Users> users = new ArrayList<>();
		Connection conn = null;
		try {
			conn = getJdbcTemplateConn();
			JdbcTemplate template = new JdbcTemplate(new SingleConnectionDataSource(conn, false));

			List<String> deptList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			StringBuilder query = new StringBuilder();
			for (int i = 0; i < deptList.size(); i++) {
				if (deptList.size() - 1 == i) {
					query.append("'" + deptList.get(i) + "'");
				} else {
					query.append("'" + deptList.get(i) + "'").append(",");
				}
			}

			String sql = "SELECT * from public.users where department IN (" + query + ")";

			users = template.query(sql, new BeanPropertyRowMapper<Users>(Users.class));
			conn.close();
		} catch (SQLException e) {
			log.error("Error occured while fetching data from users " + e.getMessage());

			try {
				conn.close();
			} catch (SQLException e1) {
				log.error("Error closing DB connection " + e.getMessage());

			}

			log.error("Error closing DB connection " + e.getMessage());
		}

		return users;
	}

	private Connection getJdbcTemplateConn() throws SQLException {
		HikariConfig config = new HikariConfig();
		String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=public&ApplicationName=PCS";
		config.setJdbcUrl(url);
		config.setUsername(envusername);
		config.setPassword(envpassword);
		config.setDriverClassName("org.postgresql.Driver");
		config.setIdleTimeout(6000);
		config.setMaxLifetime(60000);
		config.setMinimumIdle(0);
		config.setMaximumPoolSize(1);
		config.setConnectionTimeout(30000);
		HikariDataSource dataSource = new HikariDataSource(config);
		Connection con = dataSource.getConnection();
		return con;
	}

	public List<Initiatives> fetchAllInitiatives() {
		List<Initiatives> list = initiativesRepo.findAll();
		return list;
	}

	@Override
	public Object getProjectsByProgramId(Long programId) {

		Object program = null;
		try {
			program = programsRepository.findById(programId);

		} catch (Exception e) {

			log.error("Exception occurred :" + e.getMessage());
		}
		// System.out.println(program);
		return program;
	}


	public List<ProjectRecentActivities> getRecentActivities(Long projectId, String timezone) {

			List<ProjectRecentActivities> recentActivities = projectRecentActivitiesRepo.getListRecentActivities(projectId);

			for (ProjectRecentActivities projectRecentActivities : recentActivities) {

				try {
					projectRecentActivities.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(projectRecentActivities.getLastModifiedTimestamp(), timezone));
				} catch (Exception e) {
					e.printStackTrace();
				}

			}

			return recentActivities;
		}
	
	/**
	Returns a HikariDataSource configured with the environment username, password, and database name.
	The database URL is constructed using the environment and the current tenant ID.
	The schema is set to "public".
	The driver class name is set to "org.postgresql.Driver".
	The idle timeout is set to 6000ms.
	The maximum lifetime is set to 60000ms.
	The minimum idle connections is set to 0.
	The maximum pool size is set to 5.
	@return a configured HikariDataSource object.
	*/
	private HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=" + Utils.getTenantId()+"&ApplicationName=PCS";
		ds.setJdbcUrl(url);
		ds.setSchema("public");
		ds.setDriverClassName("org.postgresql.Driver");
		ds.setIdleTimeout(6000);
		ds.setMaxLifetime(60000);
		ds.setMinimumIdle(0);
		ds.setMaximumPoolSize(1);
		ds.setConnectionTimeout(30000);
		return ds;
	}
}
