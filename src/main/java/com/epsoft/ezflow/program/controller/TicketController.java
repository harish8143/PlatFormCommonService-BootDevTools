package com.epsoft.ezflow.program.controller;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;

import java.util.Map;
import java.util.Base64.Encoder;
import java.util.Base64;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.service.TicketService;


@RestController
@RequestMapping("/platform-service/support")
public class TicketController {
	
	
	public static Logger LOGGER = Logger.getLogger(TicketController.class);
	
	@Autowired
	RestTemplate restTemplate;
	
	@Autowired
	TicketService ticketService;
	
	@GetMapping(value = "/getTicketsByUser")//from DB
	public String getTicketList() {
		String tickets = null ;
		LOGGER.debug("START: fetchAllTickets() method");
			
		try {
			tickets = ticketService.fetchAllTickets();
			LOGGER.info("tickets :: "+ tickets);
			
		}
		catch (Exception e) {
		LOGGER.error("Error occured while fetching tickets" + e.getMessage());
		
		}
		return tickets;		 
	}
	
	@PostMapping(value="/deleteTicket")//from DB
	public ResponseEntity<Map<String, Object>> deleteTicket(@RequestParam("ticketId") Long ticketId) {
		LOGGER.debug("ticketId :: "+ticketId);
		Map<String, Object> response = new HashMap<>();
		response = ticketService.deleteTicketById(ticketId);
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}
	
	@PostMapping(value="/addTicket")//Using EZSupport API 
	public String createTicket(@RequestBody String ticketData) {
		LOGGER.debug("adding Ticket");
		LOGGER.debug("ticketData :: "+ticketData );
		String resp = null;
		ResponseEntity<String> response = null;
		Date date = new Date();
		LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		int year = localDate.getYear();
		String currentdate = (date.getMonth() + 1) + "/" + date.getDate() + "/" + year + " "
				+ date.getHours() + ":" + date.getMinutes() + ":" + date.getSeconds();
		Encoder encoder = Base64.getEncoder();
		String encodedDate = encoder.encodeToString(currentdate.getBytes());
		
		String ticketName = "NewTestTicketxyz123";
		String mailId = "aditya.jandhyala@epsoftinc.com";
		
		String url = "http://supportdev.aiotal.in:81/services/CrudService.svc/addTableRowTicket";
		
		try {
			
			String json = "{\r\n" + "  \"tablename\": \"Ticket\",\r\n"
					+ "  \"Values\": \"{\\\"Title\\\":\\\"" + ticketName + "\\\",\\\"Description\\\":\\\""
					+ ticketName
					+ " Bot has Failed\\\",\\\"Department\\\":\\\"MQ==\\\",\\\"Type_Id\\\":\\\"Mw==\\\",\\\"Severity_Id\\\":\\\"NA==\\\",\\\"Status_Id\\\":\\\"MQ==\\\",\\\"Attachment\\\":\\\"\\\",\\\"CreateBy\\\":159,\\\"CreateDatetime\\\":\\\""
					+ encodedDate + "\\\",\\\"UpdateBy\\\":\\\"\\\",\\\"UpdateDatetime\\\":\\\""
					+ encodedDate + "\\\",\\\"Status\\\":\\\"dHJ1ZQ==\\\"}\",\r\n" + "  \"email\": \""
					+ mailId + "\",\r\n" + "  \"type\": \"NewTicket\",\r\n"
					+ "  \"ticketID\": \"\",\r\n" + "  \"Value\": \"\"\r\n" + "}";
						
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			//HttpEntity<String> entity = new HttpEntity<>(json, headers);
			HttpEntity<String> entity = new HttpEntity<>(ticketData, headers);
			RestTemplate restTemplate = new RestTemplate();
			
			response = restTemplate.postForEntity(url, entity, String.class);
			resp = response.getBody();
			LOGGER.info("resp :: "+resp );
			
		}catch(Exception e) {
			return e.getMessage();
		}
	
		if(resp.contains("true"))
			return "Ticket Created Sucessfully";
		else
			return "Unable to create Ticket";
	}
	
	
	@GetMapping(value = "/getTypebydepId")//from EzSupport API call
	public String getTypebyDept(@RequestParam("deptId") String deptId) {
		LOGGER.debug("Getting Types by Department : "+deptId);
		 HttpHeaders headers = new HttpHeaders();
		 headers.set(HttpHeaders.ACCEPT, MediaType.ALL_VALUE);
		 headers.setContentType(MediaType.APPLICATION_JSON);
		 HttpEntity<String> entity = new HttpEntity<String>(headers);
	     String deptTypes = restTemplate.exchange(
	    	         "http://supportdev.aiotal.in:81/services/CrudService.svc/getTypebydepID?depID="+deptId, HttpMethod.GET, entity, String.class).getBody();
	      deptTypes = deptTypes.replace("\\\"", "\"");
	      return deptTypes;		
	}
	
	@GetMapping(value = "/getTicketsByUser1")//using EZsupport API call
	 public String getProductList() {
		 
		 HttpHeaders headers = new HttpHeaders();
		 headers.set(HttpHeaders.ACCEPT, MediaType.ALL_VALUE);
		 headers.setContentType(MediaType.APPLICATION_JSON);
		 HttpEntity<String> entity = new HttpEntity<String>(headers);
		 
		 String ticketData  =  restTemplate.exchange(
				 "http://supportdev.aiotal.in:81/services/CrudService.svc/getTableDataByUserID?tablename=Ticket&CreateBy=159", HttpMethod.GET, entity, String.class).getBody();
		 System.out.println(" Before ::"+ticketData);
		 ticketData = ticketData.replace("\\", "");
		 return ticketData;
	 }
	
	
	//for editing ticket ..............
	
	@PostMapping(value="/addTicketComment")//from DB
	public String createTicketComment(@RequestBody String values) {
		LOGGER.debug("Creating Ticket Comment ....");
		String response = ticketService.createTicketComment(values);
		return response;
	
	}
	
	
	
	/*@PostMapping(value="/addTicketComment") //Using EzSupport API call
	public String createTicketComment(@RequestBody String values) {
		//values = values.replace("\"", "\\\"");
		String resp = null;
		ResponseEntity<String> response = null;
		String url = "http://supportdev.aiotal.in:81/services/CrudService.svc/createTableRow?&tablename=Ticket_Comment&Values ="+values;
		try {
			
			System.out.println("values :: "+values);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<>(values, headers);
			
			System.out.println("url :: "+url);
			RestTemplate restTemplate = new RestTemplate();
			response = restTemplate.postForEntity(url, entity, String.class);
			
			resp = response.getBody();
			System.out.println("resp :: "+resp );
			
		}catch(Exception e) {
			return e.getMessage();
		}
		
		return resp;
	}*/
	
	@GetMapping(value = "/getTicketCommentsById")//from DB
	 public String getTicketComments(@RequestParam("ticketId") Long ticketId) {
		LOGGER.debug("Getting Ticket comments By Id");
		String ticketComments = ticketService.getTicketComment(ticketId);
	return ticketComments;
	}
		
	
	
	
	
	/*@GetMapping(value = "/getTicketCommentsById")//Using EzSupport API call
	 public String getTicketComments(@RequestParam("ticketId") String ticketId) {
		
		try {
			
			System.out.println("ticketId :: "+ticketId);
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.ALL_VALUE);
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<String>(headers);
			String url = "http://supportdev.aiotal.in:81/services/CrudService.svc/getTableDataById?tablename=Ticket_Comment&id={Ticket_Id:"+ticketId+"}";
			System.out.println("url ::"+url);
			String ticketComments =restTemplate.exchange(
					"http://supportdev.aiotal.in:81/services/CrudService.svc/getTableDataById?tablename=Ticket_Comment&id={Ticket_Id:"+ticketId+"}", HttpMethod.GET, entity, String.class).getBody();*/
			
					
					//Using getForObject
			/*String ticketComments = restTemplate.getForObject(url,String.class);
			System.out.println("ticketComments ::"+ticketComments);*/
			
			//Using URI
			/*String criterion = "?tablename=Ticket_Comment&id={\"Ticket_Id\":\"1190\"}";
		    String url1 = "http://supportdev.aiotal.in:81/services/CrudService.svc/getTableDataById";

		    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url1).queryParam("criterion", criterion);
		    String ticketComments1 = restTemplate.getForObject(builder.build().toUri(),String.class);*/

		   
			/*return ticketComments;
		}catch(Exception e) {
			
			return e.getMessage();
			
		}	
		
	}*/
	
	@PostMapping(value="/updateTicket")//Using Ezsupport API call
	public String updateTicket(@RequestBody String ticketData) {
		LOGGER.debug("Updating Ticket");
		String resp = null;
		ResponseEntity<String> response = null;
		
		String url = "http://supportdev.aiotal.in:81/services/CrudService.svc/updateTableRowTicket";
		try {
			
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			
			HttpEntity<String> entity = new HttpEntity<>(ticketData, headers);
			RestTemplate restTemplate = new RestTemplate();
			response = restTemplate.postForEntity(url, entity, String.class);
			resp = response.getBody();
			LOGGER.info("resp :: "+resp );
			
		}catch(Exception e) {
			return e.getMessage();
			
		}
		if(resp.contains("true"))
			return "Ticket Updated Sucessfully";
		else
			return "Unable to update Ticket";
		
		
	}
	
	
	
	
}



