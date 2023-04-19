package com.epsoft.ezflow.program.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.extern.log4j.Log4j2;

import org.json.simple.JSONObject;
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
import com.epsoft.ezflow.program.model.ProcessQuestionnaire;
import com.epsoft.ezflow.program.model.ProcessUnderstanding;
import com.epsoft.ezflow.program.model.ProjectRecentActivities;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.RpaDesign;
import com.epsoft.ezflow.program.model.Users;
import com.epsoft.ezflow.program.service.ProcessQuestionnaireService;
import com.epsoft.ezflow.program.service.ProcessUnderstandingService;
import com.epsoft.ezflow.program.service.ProjectService;
import com.epsoft.ezflow.program.service.RpaDesignService;
import com.epsoft.ezflow.program.model.Status;
import com.epsoft.ezflow.program.repository.InitiativesRepo;
import com.epsoft.ezflow.program.repository.ProcessUnderstandingRepo;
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
@Log4j2
@RequestMapping("/platform-service/project")
public class ProjectController {

	@Autowired
	ProjectService projectService;
	
	@Autowired
	ProcessQuestionnaireService processQuestionnaireService;
	
	@Autowired
	ProcessUnderstandingService processUnderstandingService;

	@Autowired
	StatusRepo statusRepo;
	
	@Autowired
	RpaDesignService rpaDesignService;

	@Autowired
	InitiativesRepo initiativesRepo;

	@Value("${freetrailprojectlimit}")
	int freeTrialProjectLimit;

	@PostMapping(value = "/create")
	public ResponseEntity<Map<String, Object>> createProject(@RequestBody Projects project,@RequestHeader("timezone") String timezone) {
		Map<String, Object> response = new HashMap<>();
		// Usage Limitation for User Role!!
		int userProjectCount = projectService.verifyUserRoleToCreateNewProject();
		if (userProjectCount == freeTrialProjectLimit) {
			response.put("errorCode", ProgramErrorCodes.USAGE_LIMITATION.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.USAGE_LIMITATION.getErrorMsg());
			return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		}

		response = projectService.saveProject(project,timezone);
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
		log.debug("START: fetchAllPrograms() method");
		List<Object> projects = new ArrayList<>();
		try {
			projects = projectService.fetchAll(timezone, roles, name, email);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@GetMapping(value = "/fetchAllByDept")
	public ResponseEntity<?> fetchAllProjectsByDept(@RequestHeader("timezone") String timezone, String roles,
			String name, String email) {
		log.debug("START: fetchAllPrograms() method");
		List<Object> projects = new ArrayList<>();
		try {
			projects = projectService.fetchAllByDept(timezone, roles, name, email);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@GetMapping(value = "/getProgramDetailsById")
	public ResponseEntity<?> getProgramDetailsById(Long programId) {
		log.debug("START: getProgramDetailsById() method");

		Object projects;
		try {
			projects = projectService.getProjectsByProgramId(programId);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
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
	public ResponseEntity<?> fetchAllProjectsByProgramId(@RequestParam("programId") Long programId, @RequestHeader("timezone") String timezone) {
		log.debug("START: fetchAllPrograms() method");
		List<Projects> projects = new ArrayList<>();
		try {
			projects = projectService.fetchAllByProgramId(programId, timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@GetMapping(value = "/findProjectById")
	public ResponseEntity<?> fetchProjectsByProjectId(Long projectId,@RequestHeader("timezone") String timezone) {
		log.debug("START: fetchProjectsByProjectId() method");
		Projects resources = null;
		try {
			resources = projectService.fetchResourcesByProjectId(projectId,timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		log.debug("END: fetchProjectsByProjectId() method");
		return new ResponseEntity<>(resources, HttpStatus.OK);
	}

	@PostMapping(value = "/addResources")
	public ResponseEntity<?> addResourceByProjectId(@RequestBody Projects projects) {

		log.debug("START: addResourceByProjectId() method");
		Map<String, Object> response = new HashMap<>();
		response = projectService.updateResources(projects);
		log.debug("END: addResourceByProjectId() method");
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
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(projects, HttpStatus.OK);
	}

	@GetMapping(value = "/getUnassignedProjects")
	public ResponseEntity<?> getProjects(@RequestHeader("timezone") String timezone, String roles, String name,
			String email) {

		List<Projects> projects = new ArrayList<>();
		try {
			projects = projectService.getProjects(timezone, roles, name, email);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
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
	
	//Projects Status

		@GetMapping(value = "/getQuickSnapshots")
		public List<HashMap<String, Integer>> getQuickSnapshots(@RequestParam Long projectId) throws Exception {
			return projectService.getQuickSnapshots(projectId);
		}

	@PostMapping(value = "/addNewStatus")
	public ResponseEntity<?> saveStatus(@RequestBody Status status) {
		log.debug("status:::" + status);
		status.setDeleteStatus(true);

		try {
			statusRepo.save(status);
		} catch (Exception e) {
			log.error("Error occured while adding Status" + e.getMessage());
			return new ResponseEntity<>(Constants.STATUS_EXISTED, HttpStatus.OK);

		}
		return new ResponseEntity<>("saved", HttpStatus.OK);
	}

	@PostMapping(value = "/deleteStatus")
	public ResponseEntity<?> deleteStatus(@RequestParam("statusId") Long statusId) {
	    try {
	        Optional<Status> status = statusRepo.findById(statusId);
	        if (status.isPresent()) {
	            Boolean deleteStatus = status.get().getDeleteStatus();
	            if (deleteStatus) {
	                statusRepo.deleteById(statusId);
	                return new ResponseEntity<>("Status deleted", HttpStatus.OK);
	            } else {
	                return new ResponseEntity<>("Default Status cannot be deleted", HttpStatus.OK);
	            }
	        } else {
	            return new ResponseEntity<>("Status not found", HttpStatus.NOT_FOUND);
	        }
	    } catch (Exception e) {
	        log.error("Error occurred while deleting Status: " + e.getMessage());
	        return new ResponseEntity<>("Fail to delete status", HttpStatus.INTERNAL_SERVER_ERROR);
	    }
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
			log.error("Error occured " + e.getMessage());

			return new ResponseEntity<>("Could not get users due to :" + e.getMessage(), HttpStatus.OK);

		}

	}// initiatives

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
			log.error("Error occured while adding initiatives" + e.getMessage());
			return new ResponseEntity<>(Constants.INITIATIVES_ADDED, HttpStatus.OK);

		}
		return new ResponseEntity<>("saved", HttpStatus.OK);
	}
	
	@PostMapping(value = "/saveProcessUnderstanding")
	public ResponseEntity<?> savec(@RequestBody ProcessUnderstanding processUnderstanding) {
		JSONObject json = null;
		try {
			 json = processUnderstandingService.saveProcessUnderstanding(processUnderstanding);
		} catch (Exception e) {
			log.error("Error occured while saving ProcessUnderstanding" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSUNDERSTANDING_CREATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/updateProcessUnderstanding")
	public ResponseEntity<?> updateProcessUnderstanding(@RequestBody ProcessUnderstanding processUnderstanding) {
		JSONObject json = null;
		try {
			 json = processUnderstandingService.updateProcessUnderstanding(processUnderstanding);
		} catch (Exception e) {
			log.error("Error occured while updating ProcessUnderstanding" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSUNDERSTANDING_UPDATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@GetMapping(value = "/fetchProcessUnderstanding")
	public ResponseEntity<?> fetchProcessUnderstanding(@RequestParam Long projectId,@RequestHeader(name = "timezone") String timezone) {
		JSONObject json = null;
		try {
			 json = processUnderstandingService.fetchProcessUnderstanding(projectId,timezone);
		} catch (Exception e) {
			log.error("Error occured fetching updating ProcessUnderstanding" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSUNDERSTANDING_FETCH_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/saveProcessQuestionnaire")
	public ResponseEntity<?> savec(@RequestBody ProcessQuestionnaire processQuestionnaire) {
		JSONObject json = null;
		try {
			 json = processQuestionnaireService.saveProcessQuestionnaire(processQuestionnaire);
		} catch (Exception e) {
			log.error("Error occured while saving ProcessQuestionnaire" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSQUESTIONNAIRE_CREATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/updateProcessQuestionnaire")
	public ResponseEntity<?> updateProcessQuestionnaire(@RequestBody ProcessQuestionnaire processQuestionnaire) {
		JSONObject json = null;
		try {
			 json = processQuestionnaireService.updateProcessQuestionnaire(processQuestionnaire);
		} catch (Exception e) {
			log.error("Error occured while updating ProcessQuestionnaire" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSQUESTIONNAIRE_UPDATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	
	@GetMapping(value = "/fetchProcessQuestionnaire")
	public ResponseEntity<?> fetchProcessQuestionnaire(@RequestParam Long projectId,@RequestHeader(name = "timezone") String timezone) {
		JSONObject json = null;
		try {
			 json = processQuestionnaireService.fetchProcessQuestionnaire(projectId,timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching ProcessQuestionnaire" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSQUESTIONNAIRE_FETCH_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/deleteProcessQuestionnaire")
	public ResponseEntity<?> deleteProcessQuestionnaire(@RequestBody ProcessQuestionnaire processQuestionnaire) {
		JSONObject json = null;
		try {
			 json = processQuestionnaireService.deleteProcessQuestionnaire(processQuestionnaire.getQuestionId(),processQuestionnaire.getDeleteType());
		} catch (Exception e) {
			log.error("Error occured while deleting ProcessQuestionnaire" + e.getMessage());
			return new ResponseEntity<>(Constants.PROCESSQUESTIONNAIRE_DELETION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/saveRpaDesign")
	public ResponseEntity<?> saveRpaDesign(@RequestBody List<RpaDesign> rpaDesignList) {
		JSONObject json = null;
		try {
			 json = rpaDesignService.saveRpaDesign(rpaDesignList);
		} catch (Exception e) {
			log.error("Error occured while saving RpaDesign" + e.getMessage());
			return new ResponseEntity<>(Constants.RPADESIGN_CREATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/updateRpaDesign")
	public ResponseEntity<?> updateRpaDesign(@RequestBody RpaDesign rpaDesign) {
		JSONObject json = null;
		try {
			 json = rpaDesignService.updateRpaDesign(rpaDesign);
		} catch (Exception e) {
			log.error("Error occured while updating RpaDesign" + e.getMessage());
			return new ResponseEntity<>(Constants.RPADESIGN_UPDATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@PostMapping(value = "/deleteRpaDesign")
	public ResponseEntity<?> deleteRpaDesign(@RequestBody RpaDesign rpaDesign) {
		JSONObject json = null;
		try {
			 json = rpaDesignService.deleteRpaDesign(rpaDesign);
		} catch (Exception e) {
			log.error("Error occured while deleting RpaDesign" + e.getMessage());
			return new ResponseEntity<>(Constants.RPADESIGN_DELETION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@GetMapping(value = "/fetchRpaDesign")
	public ResponseEntity<?> fetchRpaDesign(@RequestParam Long taskId, @RequestHeader(name = "timezone") String timezone) {
		JSONObject json = null;
		try {
			 json = rpaDesignService.fetchRpaDesign(taskId,timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching RpaDesign" + e.getMessage());
			return new ResponseEntity<>(Constants.RPADESIGN_FETCH_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);

		}
		return new ResponseEntity<>(json, HttpStatus.OK);
	}
	
	@GetMapping(value = "/get-list-of-recentActivities")
	public ResponseEntity<?> getListOfRecentActivities(@RequestParam Long projectId,@RequestHeader("timezone") String timezone) {
		List<ProjectRecentActivities> recentActivities = new ArrayList<>();
		try {
			recentActivities = projectService.getRecentActivities(projectId, timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(recentActivities, HttpStatus.OK);
	}
	
	
	
	

}
