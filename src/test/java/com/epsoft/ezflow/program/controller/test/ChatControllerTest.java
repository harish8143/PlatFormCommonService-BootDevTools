package com.epsoft.ezflow.program.controller.test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.ChatController;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.ChatMessage;
import com.epsoft.ezflow.program.service.ChatServcie;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ChatControllerTest {

	@InjectMocks
	ChatController chatController;

	@Mock
	ChatServcie chatService;
	
	@Mock
	ChatMessage chatMessage;
	
	@Mock
    private Exception exception;

	@Before
	public void setup() {
		ChatMessage  chatMessage = new ChatMessage();
	}

	@Test
	public void testGetChatDataSuccess() {
		Long projectId = 1L;
		String timezone = "Asia/Calcutta";
		List<ChatMessage> chatMessageList = new ArrayList<>();
		ChatMessage chatMessage = new ChatMessage();
		chatMessage.setId(1L);
		chatMessage.setMessage("test message");
		chatMessageList.add(chatMessage);
		when(chatService.getAllChatDataOfProject(projectId, timezone)).thenReturn(chatMessageList);
		ResponseEntity<?> responseEntity = chatController.getChatData(projectId, timezone);
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals(chatMessageList, responseEntity.getBody());
	}

	@Test
	public void testGetChatDataException() {
		Long projectId = 1L;
		String timezone = "Asia/Calcutta";
		when(chatService.getAllChatDataOfProject(projectId, "Asia/Calcutta")).thenThrow(new RuntimeException());
		ResponseEntity<?> responseEntity = chatController.getChatData(projectId, timezone);
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals(Constants.RECORD_NOT_FOUND, responseEntity.getBody());
	}

	@Test
	public void testSaveChatDataSuccess() {
		Map<String, Object> response = new HashMap<>();
		response.put("message", "Chat message saved successfully");
		when(chatService.saveChatData(chatMessage)).thenReturn(response);

		ResponseEntity<Map<String, Object>> result = chatController.saveChatData(chatMessage);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
		
	}
		 
	@Test
	public void testSaveChatDataException() {
		
		Mockito.when(exception.getMessage()).thenReturn("error message");
        ResponseEntity<Map<String, Object>> response = chatController.saveChatData(chatMessage);;
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("Error occured while saving the chat message", "error message");
        //assertEquals(expectedResponse, "{Error occured while saving the chat message=error message}");
       // assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
	}

}


