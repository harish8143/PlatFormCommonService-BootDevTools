package com.epsoft.ezflow.program.service;

import java.util.Map;



public interface TicketService {
	
	String fetchAllTickets();
	Map<String, Object>deleteTicketById(Long ticketId);
	String createTicketComment(String ticketCommentData);
	String getTicketComment(Long ticketId);
	

}