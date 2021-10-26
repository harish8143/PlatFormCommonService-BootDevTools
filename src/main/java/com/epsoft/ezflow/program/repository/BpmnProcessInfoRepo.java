package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.BpmnProcessInfo;

@Repository
public interface BpmnProcessInfoRepo extends JpaRepository<BpmnProcessInfo, Long> {

	@Query(value = "Select id from bpmn_process_info where category IN (?1)", nativeQuery = true)
	List<String> getProcessNameByCategory(List<String> catgoryList);

}
