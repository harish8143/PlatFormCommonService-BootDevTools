package com.epsoft.ezflow.program.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.ProcessUnderstanding;



@Repository
public interface ProcessUnderstandingRepo extends JpaRepository<ProcessUnderstanding, Long> {
	
	@Modifying
	@Transactional
	@Query(value = "update process_understanding set business_challenge = ?1, purpose = ?2, benefits = ?3, modified_at = ?4 where processunderstanding_id =?5", nativeQuery = true)
	public void update(String businessChallenge, String purpose, String benefits, LocalDateTime modifiedAt, Long id);
	
	@Query(value = "select * from process_understanding where project_id = ?1", nativeQuery = true)
	public List<ProcessUnderstanding> findByProjectId(Long projectId);
	
	@Query(value = "select logo from public.logo where id = ?1", nativeQuery = true)
	public String findlogo(Long id);

}
