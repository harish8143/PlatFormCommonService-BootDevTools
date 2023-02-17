package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
	public List<ChatMessage> getAllChatDataOfProject(Long projectId, Long limit) {
		List<ChatMessage> chatMessage = new ArrayList<>();

		try {
			chatMessage = chatRepository.getAllChatDataOfProject(projectId, limit);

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
}
