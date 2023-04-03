package com.epsoft.ezflow.program.repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;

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
	
	
	@Query(value = "select meta_status_definition as bot_status ,COUNT(rpa_config_bot_environment_active_version.bot_id) as bot_count FROM rpa_config_bot_environment_active_version \r\n"
		+ "INNER JOIN public.rpa_meta_bot_master ON rpa_config_bot_environment_active_version.bot_id=rpa_meta_bot_master.bot_id\r\n"
		+ "LEFT OUTER JOIN category ON rpa_meta_bot_master.department=category.category_id\r\n"
		+"INNER JOIN public.rpa_meta_status ON rpa_meta_status.meta_status_code=rpa_config_bot_environment_active_version.bot_run_status_id\r\n"
		+"WHERE public.rpa_meta_bot_master.bot_delete_status = false  AND public.rpa_meta_status.meta_status_definition IN ('Success', 'Failure', 'New', 'Running', 'Killed', 'Stopped')\r\n"
		+"GROUP BY public.rpa_meta_status.meta_status_definition", nativeQuery = true)
	List<Map<String, Object>> fetchStatusAndCountBots();

	}