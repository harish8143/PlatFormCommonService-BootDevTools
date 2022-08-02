package com.epsoft.ezflow.program.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.RpaDesign;



public interface RpaDesignRepo extends JpaRepository<RpaDesign, Long>{

	@Modifying
	@Transactional
	@Query(value = "update rpa_design set steps = ?1, description  = ?2, configuration = ?3, modified_at = ?4 where id =?5", nativeQuery = true)
	void update(String steps, String description, String configuration, LocalDateTime modifiedAt, Long id);

	@Query(value = "select * from rpa_design where task_id =?1 ORDER BY created_at asc", nativeQuery = true)
	List<RpaDesign> findByTaskId(Long taskId);
	
	@Query(value = "select * from rpa_design where project_id =?1 ORDER BY created_at asc", nativeQuery = true)
	List<RpaDesign> findByProjectId(Long taskId);


}
