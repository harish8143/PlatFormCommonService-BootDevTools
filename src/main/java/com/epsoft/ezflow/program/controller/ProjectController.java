package com.epsoft.ezflow.program.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.service.ProjectService;


/**
 * Rest Controller class for handling Program related Operations.
 * @author harish.reddi
 *
 */

@CrossOrigin
@RestController
@RequestMapping("/api/project")
public class ProjectController {
	
	@Autowired
	ProjectService projectService;
	
	@PostMapping(value = "/create")
	public ResponseEntity<Map<String, Object>> createProgram(@RequestBody Projects project){
		Map<String, Object> response = new HashMap<>();
		response = projectService.saveProject(project);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		
	}
	
	@PostMapping(value = "/updateproject")
	public ResponseEntity<Map<String, Object>> updateProject(@RequestBody Projects projects){
		Map<String, Object> response = new HashMap<>();
		response = projectService.updateProject(projects);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
	}

}
