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
	
	
	@Query(value = "SELECT all_statuses.meta_status_definition AS bot_status, " 
            + "COALESCE(counted_bots.bot_count, 0) AS bot_count " 
            + "FROM ( " 
            + "SELECT meta_status_definition " 
            + "FROM public.rpa_meta_status " 
            + "WHERE meta_status_definition IN ('Success', 'Failure', 'New', 'Running', 'Killed', 'Stopped') " 
            + ") all_statuses " 
            + "LEFT JOIN ( " 
            + "SELECT public.rpa_meta_status.meta_status_definition AS bot_status, " 
            + "COUNT(CASE " 
            + "WHEN rpa_config_bot_environment_active_version.bot_run_status_id = public.rpa_meta_status.meta_status_code THEN 1 " 
            + "ELSE NULL " 
            + "END) AS bot_count " 
            + "FROM rpa_config_bot_environment_active_version " 
            + "INNER JOIN public.rpa_meta_bot_master ON rpa_config_bot_environment_active_version.bot_id = rpa_meta_bot_master.bot_id " 
            + "LEFT OUTER JOIN category ON rpa_meta_bot_master.department = category.category_id " 
            + "LEFT OUTER JOIN public.rpa_meta_status ON rpa_meta_status.meta_status_code = rpa_config_bot_environment_active_version.bot_run_status_id " 
            + "WHERE public.rpa_meta_bot_master.bot_delete_status = false " 
            + "AND public.rpa_meta_status.meta_status_definition IN ('Success', 'Failure', 'New', 'Running', 'Killed', 'Stopped') " 
            + "GROUP BY public.rpa_meta_status.meta_status_definition " 
            + ") counted_bots " 
            + "ON all_statuses.meta_status_definition = counted_bots.bot_status", 
            nativeQuery = true)
			List<Map<String, Object>> fetchStatusAndCountBots();

	
	}
