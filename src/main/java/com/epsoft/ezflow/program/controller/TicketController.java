package com.epsoft.ezflow.program.controller;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.service.ProjectService;
import com.epsoft.ezflow.program.service.TicketService;


@RestController
@RequestMapping("/platform-service/support")
public class TicketController {
	
	
	public static Logger LOGGER = Logger.getLogger(TicketController.class);
	
	@Autowired
	TicketService ticketService;
	
	@GetMapping(value = "/getTicketsByUser")
	 public String getTicketList() {
		String tickets = null ;
		LOGGER.debug("START: fetchAllTickets() method");
		//JSONArray tickets = new JSONArray();
		
		try {
			tickets = ticketService.fetchAllTickets();
			LOGGER.info("tickets :: "+ tickets);
			
		}
		catch (Exception e) {
		LOGGER.error("Error occured while fetching tickets" + e.getMessage());
		
		}
		return tickets;
		
		
		 
	 }

}

