package com.epsoft.ezflow.program.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.ProcessQuestionnaire;


@Repository
public interface ProcessQuestionnaireRepo extends JpaRepository<ProcessQuestionnaire, Long>{

	@Modifying
	@Transactional
	@Query(value = "update process_questionnaire set question = ?1, answer = ?2, answered_by  = ?3, answeredby_userid = ?4, modified_at = ?5 where question_id =?6", nativeQuery = true)
	void update(String question, String answer, String answeredBy, String answeredByUserId, LocalDateTime modifiedAt, Long questionId);

	@Query(value = "select * from process_questionnaire where project_id = ?1", nativeQuery = true)
	List<ProcessQuestionnaire> findByProjectId(Long projectId);

	@Modifying
	@Transactional
	@Query(value = "delete from process_questionnaire where question_id = ?1", nativeQuery = true)
	void deleteByQuestionId(Long questionId);
	
	@Modifying
	@Transactional
	@Query(value = "update process_questionnaire set answer = ?2 where question_id = ?1", nativeQuery = true)
	void deleteAnswerByQuestionId(Long questionId, String answer);

}
