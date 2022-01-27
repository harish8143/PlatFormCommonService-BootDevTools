package com.epsoft.ezflow.program.controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Initiatives;
import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.Users;
import com.epsoft.ezflow.program.service.ProjectService;

import com.epsoft.ezflow.program.model.Status;
import com.epsoft.ezflow.program.repository.InitiativesRepo;
import com.epsoft.ezflow.program.repository.StatusRepo;

/**
 * Rest Controller class for handling Program related Operations.
 * 
 * @author harish.reddi
 *
 */

@CrossOrigin
@RestController
@RefreshScope
@RequestMapping("/platform-service/project")
public class ProjectController {

	public static Logger LOGGER = Logger.getLogger(ProjectController.class);

	@Autowired
	ProjectService projectService;

	@Autowired
	StatusRepo statusRepo;
	
	@Autowired
	InitiativesRepo initiativesRepo;
	
	@Value("${freetrailprojectlimit}")
	int freeTrialProjectLimit;

	@PostMapping(value = "/create")
	public ResponseEntity<Map<String, Object>> createProject(@RequestBody Projects project) {
		Map<String, Object> response = new HashMap<>();
		//Usage Limitation for User Role!!
		int  userProjectCount = projectService.verifyUserRoleToCreateNewProject();
		if(userProjectCount == freeTrialProjectLimit) {
			response.put("errorCode", ProgramErrorCodes.USAGE_LIMITATION.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.USAGE_LIMITATION.getErrorMsg());
			return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		}
		
		response = projectService.saveProject(project);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);

	}

	@PostMapping(value = "/updateproject")
	public ResponseEntity<Map<String, Object>> updateProject(@RequestBody Projects projects) {
		Map<String, Object> response = new HashMap<>();
		response = projectService.updateProject(projects);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	@GetMapping(value = "/fetchAll")
	public ResponseEntity<?> fetchAllProjects(@RequestHeader("timezone") String timezone, String roles, String name,
			String email) {
		LOGGER.debug("START: fetchAllPrograms() method");
		List<Object> projects = new ArrayList<>();
		try {
			projects = projectService.fetchAll(timezone, roles, name, email);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}
	@GetMapping(value = "/fetchAllByDept")
	public ResponseEntity<?> fetchAllProjectsByDept(@RequestHeader("timezone") String timezone, String roles, String name,
			String email) {
		LOGGER.debug("START: fetchAllPrograms() method");
		List<Object> projects = new ArrayList<>();
		try {
			projects = projectService.fetchAllByDept(timezone, roles, name, email);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}
	
	@GetMapping(value = "/getProgramDetailsById")
	public ResponseEntity<?> getProgramDetailsById(Long programId) {
		LOGGER.debug("START: getProgramDetailsById() method");
	
		Object projects;
		try {
			projects = projectService.getProjectsByProgramId(programId);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}
	
	

	@PostMapping(value = "/deleteproject")
	public ResponseEntity<Map<String, Object>> deleteProject(@RequestBody List<Projects> projects) {
		Map<String, Object> response = new HashMap<>();
		response = projectService.deleteProject(projects);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	@GetMapping(value = "/findByProgramId")
	public ResponseEntity<?> fetchAllProjectsByProgramId(@RequestParam("programId") Long programId) {
		LOGGER.debug("START: fetchAllPrograms() method");
		List<Projects> projects = new ArrayList<>();
		try {
			projects = projectService.fetchAllByProgramId(programId);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@GetMapping(value = "/findProjectById")
	public ResponseEntity<?> fetchProjectsByProjectId(Long projectId) {
		LOGGER.debug("START: fetchProjectsByProjectId() method");
		Projects resources = null;
		try {
			resources = projectService.fetchResourcesByProjectId(projectId);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		LOGGER.debug("END: fetchProjectsByProjectId() method");
		return new ResponseEntity<>(resources, HttpStatus.OK);
	}

	@PostMapping(value = "/addResources")
	public ResponseEntity<?> addResourceByProjectId(@RequestBody Projects projects) {

		LOGGER.debug("START: addResourceByProjectId() method");
		Map<String, Object> response = new HashMap<>();
		response = projectService.updateResources(projects);
		LOGGER.debug("END: addResourceByProjectId() method");
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	/**
	 * Delete later this is old one
	 * 
	 * @param timezone
	 * @return
	 */
	@GetMapping(value = "/getUnassignedProjectsOld")
	public ResponseEntity<?> getProjectsOld(@RequestHeader("timezone") String timezone) {

		List<Projects> projects = new ArrayList<>();
		try {
			projects = projectService.getProjectsOld(timezone);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@GetMapping(value = "/getUnassignedProjects")
	public ResponseEntity<?> getProjects(@RequestHeader("timezone") String timezone,String roles, String name,
			String email) {

		List<Projects> projects = new ArrayList<>();
		try {
			projects = projectService.getProjects(timezone,roles,name,email);
		} catch (Exception e) {
			LOGGER.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@PostMapping(value = "/addProjectbyProgramId")
	public ResponseEntity<Map<String, Object>> addProjectToProgram(@RequestParam("programId") Long programId,
			@RequestBody Projects project) {
		Map<String, Object> response = new HashMap<>();
		response = projectService.saveProjectToProgram(project, programId);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);

	}

	@GetMapping(value = "/deleteResource")
	public ResponseEntity<Map<String, Object>> deleteResource(@RequestParam("projectId") Long projectId,
			String resource) {
		Map<String, Object> response = new HashMap<>();
		response = projectService.deleteResourceByProjectId(projectId, resource);
		return new ResponseEntity<>(response, HttpStatus.OK);

	}

	@PostMapping(value = "/deleteResources")
	public ResponseEntity<Map<String, Object>> deleteResources(@RequestBody List<Resources> resources) {
		Map<String, Object> response = new HashMap<>();
		response = projectService.deleteResourcesByProjectAndResource(resources);
		return new ResponseEntity<>(response, HttpStatus.OK);

	}

	// Status

	@GetMapping(value = "/fetchAllStatus")
	public ResponseEntity<?> fetchAllStatus(@RequestHeader("timezone") String timezone) {
		List<Status> response = new ArrayList<Status>();
		response = projectService.fetchAllStatus();
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping(value = "/addNewStatus")
	public ResponseEntity<?> saveStatus(@RequestBody Status status) {
		System.out.println("status:::" + status);
		status.setDeleteStatus(true);

		try {
			statusRepo.save(status);
		} catch (Exception e) {
			LOGGER.error("Error occured while adding Status" + e.getMessage());
			return new ResponseEntity<>(Constants.STATUS_EXISTED, HttpStatus.OK);

		}
		return new ResponseEntity<>("saved", HttpStatus.OK);
	}

	@PostMapping(value = "/deleteStatus")
	public ResponseEntity<?> deleteStatus(@RequestParam("statusId") Long statusId) {

		try {
			Optional<Status> status = statusRepo.findById(statusId);
			Boolean deleteStatus = status.get().getDeleteStatus();
			if (deleteStatus)
				statusRepo.deleteById(statusId);
			else
				return new ResponseEntity<>("Default Status cannot be deleted", HttpStatus.OK);
		} catch (Exception e) {
			LOGGER.error("Error occured while deleting Status" + e.getMessage());
			return new ResponseEntity<>("Fail to delete status", HttpStatus.OK);

		}
		return new ResponseEntity<>("deleted", HttpStatus.OK);

	}

	@PostMapping(value = "/addProjecttoexistingProgram/{programId}")
	public ResponseEntity<Map<String, Object>> addProjectToexistingProgram(@PathVariable Long programId,
			@RequestBody List<Long> projectids) {

		Map<String, Object> response = new HashMap<>();
		response = projectService.addProjectToexistingProgram(programId, projectids);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	@GetMapping(value = "/getallUsersByDept")
	public ResponseEntity<?> getAllUsersByDept() {
		List<Users> resp;
		try {
			resp = projectService.getAllUsersByDept();
			return new ResponseEntity<List<Users>>(resp, HttpStatus.OK);
		} catch (Exception e) {
			LOGGER.error("Error occured " + e.getMessage());

			return new ResponseEntity<>("Could not get users due to :" + e.getMessage(), HttpStatus.OK);

		}

	}//initiatives
	
	@GetMapping(value = "/get-initiatives")
	public ResponseEntity<?> getInitiativeList(@RequestHeader("timezone") String timezone) {
		List<Initiatives> response = new ArrayList<>();
		response = projectService.fetchAllInitiatives();
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
	@PostMapping(value = "/add-initiatives")
	public ResponseEntity<?> saveInitiatives(@RequestBody Initiatives initiatives) {
		try {
			initiativesRepo.save(initiatives);
		} catch (Exception e) {
			LOGGER.error("Error occured while adding initiatives" + e.getMessage());
			return new ResponseEntity<>(Constants.INITIATIVES_ADDED, HttpStatus.OK);

		}
		return new ResponseEntity<>("saved", HttpStatus.OK);
	}

}
