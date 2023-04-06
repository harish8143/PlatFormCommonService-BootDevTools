package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.ChatMessage;

@Repository
public interface ChatRepository extends JpaRepository<ChatMessage, Long>{
	
	@Query(value = "select * from chat_message where project_id=?1 order by id", nativeQuery = true)
	List<ChatMessage> getAllChatDataOfProject(Long projectId);
	
	@Query(value = "select * from chat_message where project_id=?1 order by id", nativeQuery = true)
	List<ChatMessage> getChatMessagesByProjectId(int projectId);
	
	@Modifying
	@Transactional
	@Query(value = "update chat_message set pinned_message = false where project_id =?1", nativeQuery = true)
	public void updatePinnedMessage(Integer projectId);
	
	@Modifying
	@Transactional
	@Query(value = "update chat_message set pinned_message = true where id=?1", nativeQuery = true)
	public void updatePinnedMessageById(Long id);

	@Transactional
	@Modifying
	@Query(value = "delete from chat_message where project_id = ?1", nativeQuery = true)
	public void deleteByProjectId(Long projectId);
}
