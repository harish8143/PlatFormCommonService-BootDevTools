package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.ChatMessage;

@Repository
public interface ChatRepository extends JpaRepository<ChatMessage, Long>{
	
	@Query(value = "select * from chat_message where project_id=?1 LIMIT ?2", nativeQuery = true)
	List<ChatMessage> getAllChatDataOfProject(Long projectId, Long limit);
}
