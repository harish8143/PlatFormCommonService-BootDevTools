package com.epsoft.ezflow.program.config;

import java.io.IOException;

import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import com.epsoft.ezflow.program.model.ChatMessage;
import com.epsoft.ezflow.program.repository.ChatRepository;

//@Configuration
//@EnableWebSocketMessageBroker
@ServerEndpoint("/chat")
public class WsConfig {
//	@Override
//	public void registerStompEndpoints(StompEndpointRegistry registry) {
//		registry.addEndpoint("/javatechie").withSockJS();
//	}
//	
//	@Override
//	public void configureMessageBroker(MessageBrokerRegistry registry) {
//		registry.enableSimpleBroker("/topic");
//		registry.setApplicationDestinationPrefixes("/app");
//	}

	@Autowired
	private ChatRepository chatMessageRepository;

	private SimpMessageSendingOperations messagingTemplate;

	@OnOpen
	public void open(Session session) {
		messagingTemplate = new SimpMessagingTemplate((MessageChannel) session);
	}

	@OnMessage
	public void handleMessage(String message, Session session) throws IOException {
		ChatMessage chatMessage = new ChatMessage();
		chatMessageRepository.save(chatMessage);
		messagingTemplate.convertAndSend("/topic/messages", chatMessage);
	}

}
