package com.epsoft.ezflow.program.controller;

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

import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.service.TaskService;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/task")
public class TaskController {

	public static Logger LOGGER = Logger.getLogger(TaskController.class);

	@Autowired
	TaskService taskService;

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

	@GetMapping(value ="/fetchTasksByProjectId")
	public ResponseEntity<?> fetchTask(Long projectId) {
		List<Tasks> response = new ArrayList<Tasks>();
		response = taskService.findTasksByProjectId(projectId);
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}
}
