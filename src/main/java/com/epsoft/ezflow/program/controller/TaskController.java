package com.epsoft.ezflow.program.controller;

import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
