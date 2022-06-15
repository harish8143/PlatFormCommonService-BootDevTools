package com.epsoft.ezflow.program.controller;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.log4j.Log4j2;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.ProcessDesignDocument;
import com.epsoft.ezflow.program.model.ProcessDesignDocumentTempalate;
import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.service.ProgramService;



/**
 * Rest Controller class for handling Program related Operations.
 * @author harish.reddi
 *
 */
@CrossOrigin
@RestController
@Log4j2
@RequestMapping("/platform-service/program")
public class ProgramController {
	
	@Autowired
	ProgramService programService;
	
	@PostMapping(value = "/create")
	public ResponseEntity<Map<String, Object>> createProgram(@RequestBody Programs program){
		Map<String, Object> response = new HashMap<>();
		response = programService.saveProgram(program);
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		
	}

	@GetMapping(value = "/fetchAll")
	public ResponseEntity<?> fetchAllPrograms(@RequestHeader("timezone") String timezone){
		
		log.debug("START: fetchAllPrograms() method");
		
		List<Programs> programs = new ArrayList<>();
		try {
			 programs = programService.fetchAll(timezone);	
			
		}
		catch (Exception e) {
		log.error("Error occured while fetching programs" + e.getMessage());
		return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(programs, HttpStatus.OK);
	}
	
	@GetMapping(value ="/exportProject")
	public ResponseEntity<Map<String, Object>> exportProjectDetails(Long projectId,@RequestHeader("timezone") String timezone) throws IOException{
		Map<String, Object> response = new HashMap<>();
		try {
		response = programService.exportProject(projectId,timezone);
		}catch(Exception e) {
			response.put("errorMessage", "Failed to Export Project Details");
			log.error("Error occured while export the project details" + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.OK);
		}
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}
	
	@PostMapping(value ="/exportProcessDesignDocument")
	public ResponseEntity<Map<String, Object>> exportProcessDesignDocument(@RequestBody ProcessDesignDocument request,@RequestHeader("timezone") String timezone) throws FileNotFoundException, IOException{
		Map<String, Object> response = new HashMap<>();
		try {
		response = programService.exportProcessDesignDocument(request,timezone);
		}catch(Exception e) {
			response.put("errorMessage", "Failed to Export ProjectDesignDocument");
			log.error("Error occured while Exporting ProjectDesignDocument" + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}
	
	@PostMapping(value ="/exportPDDwithTemplate")
	public ResponseEntity<Map<String, Object>> exportPDDwithTemplate(@ModelAttribute ProcessDesignDocumentTempalate processDesignDocumentTempalate){
		Map<String, Object> response = new HashMap<>();
		try {
		response = programService.exportPDDwithTemplate(processDesignDocumentTempalate);
		}catch(Exception e) {
			response.put("errorMessage", "Failed to Export ProjectDesignDocument");
			log.error("Error occured while Exporting ProjectDesignDocument" + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}
	

}

