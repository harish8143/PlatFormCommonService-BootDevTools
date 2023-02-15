package com.epsoft.ezflow.program.controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.TaskCategoryRepo;
import com.epsoft.ezflow.program.service.TaskService;

@CrossOrigin
@Log4j2
@RestController
@RequestMapping("/platform-service/task")
public class TaskController {

	@Autowired
	TaskService taskService;

	@Autowired
	TaskCategoryRepo taskCategoryRepo;

	@PostMapping(value = "/create")
	public ResponseEntity<Map<String, Object>> createTask(@RequestBody Tasks task) {
		Map<String, Object> response = new HashMap<>();
		response = taskService.saveTask(task);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);

	}

	@GetMapping(value = "/fetchAll")
	public ResponseEntity<?> fetchAllTasks(@RequestHeader("timezone") String timezone) {
		List<Tasks> tasks = new ArrayList<>();
		try {
			tasks = taskService.fetchAll(timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching tasks" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(tasks, HttpStatus.OK);

	}

	@PostMapping(value = "/delete")
	public ResponseEntity<Map<String, Object>> deleteTask(@RequestBody List<Tasks> tasks) {
		Map<String, Object> response = new HashMap<>();
		response = taskService.deleteTask(tasks);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	@PostMapping(value = "/update")
	public ResponseEntity<Map<String, Object>> updateTask(@RequestBody Tasks tasks) {
		Map<String, Object> response = new HashMap<>();
		response = taskService.updateTask(tasks);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

	@GetMapping(value = "/fetchTasksByProjectId")
	public ResponseEntity<?> fetchTask(Long projectId,@RequestHeader String timezone) {
		log.debug("START: fetchAllPrograms() method");
		List<Tasks> response = new ArrayList<Tasks>();
		try {
			response = taskService.findTasksByProjectId(projectId,timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching programs" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(response, HttpStatus.OK);

	}

	@GetMapping(value = "/fetchTaskCategories")
	public ResponseEntity<?> fetchCategories() {
		List<TaskCategory> response = new ArrayList<TaskCategory>();
		response = taskService.fetchCategories();
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/fetchTaskCategoriesByProject")
	public ResponseEntity<?> fetchTaskCategoriesByProject(@RequestParam Long projectId) {
		List<TaskCategory> response = new ArrayList<TaskCategory>();
		response = taskService.fetchTaskCategoriesByProject(projectId);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping(value = "/saveTaskCategories")
	public ResponseEntity<?> saveCategories(TaskCategory category) {
		String userName = Utils.getUserName();
		LocalDateTime modifiedTimestamp = getCurrentTime();
		category.setCategory("Task Mining");
		category.setCreatedBy(userName);
		category.setLastModifiedBy(userName);
		category.setCreatedTimestamp(modifiedTimestamp);
		category.setLastModifiedTimestamp(modifiedTimestamp);
		taskCategoryRepo.save(category);
		return new ResponseEntity<>("saved", HttpStatus.OK);

	}

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}
	
	
	
	@GetMapping(value = "/findTaskByProjectIdAndTaskId")
	public ResponseEntity<?> fetchTaskByProjectIdAndTaskId(@RequestParam Long projectId, @RequestParam Long taskId, @RequestHeader String timezone) throws Exception {
		List<Tasks> response = new ArrayList<Tasks>();
		response = taskService.findTaskByProjectIdAndTaskId(projectId,taskId,timezone);
		return new ResponseEntity<>(response, HttpStatus.OK);

	}
	
	@PostMapping(value = "/insertTaskCategories")
	public ResponseEntity<Map<String, Object>> insertTaskCategories(@RequestBody TaskCategory taskCategory) {
		Map<String, Object> response = new HashMap<>();
		response = taskService.insertTaskCategories(taskCategory);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}
	
	@GetMapping(value = "/resourceTasksCount")
	public List<Map<String, Object>> resourceTaskCount(@RequestParam Long projectId){
		List<Map<String, Object>> response = taskService.resourceTasksCount(projectId);
		return response;
		
	}	

}
