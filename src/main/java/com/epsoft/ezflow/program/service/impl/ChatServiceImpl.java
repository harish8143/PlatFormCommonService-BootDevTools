package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.ChatMessage;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.repository.ChatRepository;
import com.epsoft.ezflow.program.service.ChatServcie;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class ChatServiceImpl implements ChatServcie {
	@Autowired
	ChatRepository chatRepository;
	
	@Override
	public List<ChatMessage> saveChatMessage(ChatMessage chatMessage,String timezone) {

		Map<String, Object> response = new HashMap<>();
		int projectId = chatMessage.getProjectId();	
		List<ChatMessage> chatMessages = new ArrayList<>();	
		Long id = chatMessage.getId();
		
		try {
			if (id == null) {
				chatMessage.setCreatedTimestamp(getCurrentTime());
				chatRepository.save(chatMessage);
				chatMessages = chatRepository.getChatMessagesByProjectId(projectId);
				for (ChatMessage eachChatMessage : chatMessages) {
					eachChatMessage.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(eachChatMessage.getCreatedTimestamp(), timezone));		
				}
				
				response.put(Constants.MESSAGE, Constants.CHAT_MESSAGE);
			} else {
				if (chatMessage.isPinnedMessage()) {
					chatRepository.updatePinnedMessage(projectId);
					chatRepository.updatePinnedMessageById(id);
					chatMessages = chatRepository.getChatMessagesByProjectId(projectId);
					for (ChatMessage eachChatMessage : chatMessages) {
						eachChatMessage.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(eachChatMessage.getCreatedTimestamp(), timezone));		
					}
				} else {
					chatRepository.updatePinnedMessage(projectId);
					chatMessages = chatRepository.getChatMessagesByProjectId(projectId);
					for (ChatMessage eachChatMessage : chatMessages) {
						eachChatMessage.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(eachChatMessage.getCreatedTimestamp(), timezone));		
					}
				}
			}
		} catch (Exception e) {
			log.error("There is an error while saving the chat message" + e.getMessage());
			response.put(Constants.MESSAGE, Constants.CHAT_MESSAGE_FAILURE);
		}
		return chatMessages;
	}

	
	

	@Override
	public List<ChatMessage> getAllChatDataOfProject(Long projectId,String timezone) {
		List<ChatMessage> chatMessage = new ArrayList<>();

		try {
			chatMessage = chatRepository.getAllChatDataOfProject(projectId);
			for (ChatMessage eachChatMessage : chatMessage) {
				eachChatMessage.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(eachChatMessage.getCreatedTimestamp(), timezone));		
			}

		} catch (Exception e) {
			log.error("There is an error while fetching the chat data" + e.getMessage());
		}

		return chatMessage;
	}

	@Override

	public Map<String, Object> saveChatData(ChatMessage chatMessage) {

		Map<String, Object> response = new HashMap<>();
		LocalDateTime now = LocalDateTime.now();
		System.out.println(now);
		chatMessage.setCreatedTimestamp(now);
		System.out.println(chatMessage);
		ChatMessage savedChatMsg = null;

		try {
			savedChatMsg = chatRepository.save(chatMessage);
			if (savedChatMsg != null) {
				response.put(Constants.MESSAGE, Constants.CHAT_MESSAGE);
			}
		} catch (Exception e) {
			log.error("There is an error while saving the chat message" + e.getMessage());
			response.put(Constants.MESSAGE, Constants.CHAT_MESSAGE_FAILURE);
		}
		return response;
	}
	
	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}
	
	
}
