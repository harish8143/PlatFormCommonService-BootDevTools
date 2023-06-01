package com.epsoft.ezflow.program.service;


import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.model.ChatMessage;

public interface ChatServcie {
	
	List<ChatMessage> saveChatMessage(ChatMessage chatMessage,String timezone);
	
	List<ChatMessage> getAllChatDataOfProject(Long projectId,String timezone);

	Map<String, Object> saveChatData(ChatMessage chatMessage);
	
}
