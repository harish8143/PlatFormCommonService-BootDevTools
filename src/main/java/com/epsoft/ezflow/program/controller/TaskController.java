package com.epsoft.ezflow.program.controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.TaskCategoryRepo;
import com.epsoft.ezflow.program.service.TaskService;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/task")
public class TaskController {

	public static Logger LOGGER = Logger.getLogger(TaskController.class);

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
			LOGGER.error("Error occured while fetching tasks" + e.getMessage());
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
	public ResponseEntity<?> fetchTask(Long projectId,@RequestHeader String timezone) throws Exception {
		List<Tasks> response = new ArrayList<Tasks>();
		response = taskService.findTasksByProjectId(projectId,timezone);
		return new ResponseEntity<>(response, HttpStatus.OK);

	}

	@GetMapping(value = "/fetchTaskCategories")
	public ResponseEntity<?> fetchCategories() {
		List<TaskCategory> response = new ArrayList<TaskCategory>();
		response = taskService.fetchCategories();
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

}
