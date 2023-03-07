package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.BpmnProcessInfo;

@Repository
public interface BpmnProcessInfoRepo extends JpaRepository<BpmnProcessInfo, Long> {

	@Query(value = "Select id from bpmn_process_info where category IN (?1) and active = true", nativeQuery = true)
	List<String> getProcessNameByCategory(List<String> catgoryList);
	
	@Modifying
	@Transactional
	@Query(value = "update bpmn_process_info set project_owner = ?1 where id = ?2 and active = true", nativeQuery = true)
	void updateProjectOwner(String projectOwner , Long bpmnId);

	@Query(value = "select count(*) from bpmn_process_info group by bpmn_model_id", nativeQuery = true)
	List<Integer> fetchCountOfProcess();

	@Query(value = "select count(*) from bpmn_process_info where bpmn_process_status='PENDING'",nativeQuery = true)
	Integer fetchCountOfProcessPending();

	@Query(value = "select * from bpmn_process_info where (bpmn_model_id, version) IN(select bpmn_model_id, MAX(version) from bpmn_process_info group by bpmn_model_id)", nativeQuery = true)
	List<Integer> fetchData();

}
