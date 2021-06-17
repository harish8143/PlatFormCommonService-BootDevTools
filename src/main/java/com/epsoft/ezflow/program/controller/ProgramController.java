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

import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.service.ProgramService;



/**
 * Rest Controller class for handling Program related Operations.
 * @author harish.reddi
 *
 */
@CrossOrigin
@RestController
@RequestMapping("/api/program")
public class ProgramController {
	
	@Autowired
	ProgramService programService;
	
	@PostMapping(value = "/create")
	public ResponseEntity<Map<String, Object>> createProgram(@RequestBody Programs program){
		Map<String, Object> response = new HashMap<>();
		response = programService.saveProgram(program);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		
	}

}

