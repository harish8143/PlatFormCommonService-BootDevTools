package com.epsoft.ezflow.program.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.ChatMessage;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.service.ChatServcie;
import com.epsoft.ezflow.program.service.impl.ChatServiceImpl;

import lombok.extern.log4j.Log4j2;

@CrossOrigin
@RestController
@RefreshScope
@Log4j2
@RequestMapping("/platform-service/chat-message")
public class ChatController {

	@Autowired
	ChatServcie chatServcie;

	@PostMapping(value = "/saveAndGetChatMessages")
	public List<ChatMessage> getChatMessages(@RequestBody ChatMessage chatMessage,@RequestHeader("timezone") String timezone) throws Exception {
		return chatServcie.saveChatMessage(chatMessage,timezone);
	}

	@GetMapping(value = "/getChatData/{projectId}")
	public ResponseEntity<?> getChatData(@PathVariable Long projectId,@RequestHeader("timezone") String timezone) {

		List<ChatMessage> chatMessage = new ArrayList<>();
		try {
			chatMessage = chatServcie.getAllChatDataOfProject(projectId,timezone);
		} catch (Exception e) {
			log.error("Error occured while fetching the chat data" + e.getMessage());
			return new ResponseEntity<>(Constants.RECORD_NOT_FOUND, HttpStatus.OK);
		}
		return new ResponseEntity<>(chatMessage, HttpStatus.OK);
	}

	@PostMapping(value = "/saveChatData")
	public ResponseEntity<Map<String, Object>> saveChatData(@RequestBody ChatMessage chatMessage) {
		Map<String, Object> response = new HashMap<>();
		try {
			response = chatServcie.saveChatData(chatMessage);
			return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		} catch (Exception e) {
			response.put("Error occured while  saving the chat message", e.getMessage());
			return new ResponseEntity<Map<String, Object>>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
