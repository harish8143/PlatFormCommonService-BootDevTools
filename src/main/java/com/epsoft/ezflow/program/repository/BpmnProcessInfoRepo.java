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
	
	
	@Query(value = "SELECT all_statuses.meta_status_definition AS bot_status, COALESCE(bot_counts.bot_count, 0) AS bot_count " +
            "FROM (SELECT meta_status_code, meta_status_definition " +
            "FROM public.rpa_meta_status " +
            "WHERE meta_status_definition IN ('New', 'Success', 'Failure', 'Stopped', 'Killed', 'Running')) AS all_statuses " +
            "LEFT JOIN (SELECT status.meta_status_code, COUNT(env.bot_id) AS bot_count " +
            "FROM (SELECT meta_status_code, meta_status_definition " +
            "FROM public.rpa_meta_status " +
            "WHERE meta_status_definition IN ('New', 'Success', 'Failure', 'Stopped', 'Killed', 'Running')) AS status " +
            "LEFT JOIN rpa_config_bot_environment_active_version AS env ON status.meta_status_code = env.bot_run_status_id " +
            "LEFT JOIN public.rpa_meta_bot_master AS bot ON env.bot_id = bot.bot_id " +
            "LEFT JOIN category ON bot.department = category.category_id " +
            "WHERE bot.bot_delete_status = false AND category.category_id IN (?1) " +
            "GROUP BY status.meta_status_code) AS bot_counts " +
            "ON all_statuses.meta_status_code = bot_counts.meta_status_code " +
            "ORDER BY CASE " +
            "WHEN all_statuses.meta_status_definition = 'Success' THEN 1 " +
            "WHEN all_statuses.meta_status_definition = 'Failure' THEN 2 " +
            "WHEN all_statuses.meta_status_definition = 'New' THEN 3 " +
            "WHEN all_statuses.meta_status_definition = 'Stopped' THEN 4 " +
            "WHEN all_statuses.meta_status_definition = 'Killed' THEN 5 " +
            "WHEN all_statuses.meta_status_definition = 'Running' THEN 6 " +
            "ELSE 7 " +
            "END ASC", nativeQuery = true)
	List<Map<String, Object>> fetchStatusAndCountBots(List<Long> listOfDepartmentIds);

	@Query(value = "select id from bpmn_process_info where active = true", nativeQuery = true)
	List<String> getProcessNames();
	
	@Query(value = "select bpmn_process_name FROM bpmn_process_info where id =?1", nativeQuery = true)
	public String getProcessNameById(long processId);

	@Query(value = "select version FROM bpmn_process_info where id =?1", nativeQuery = true)
	public Integer getVersionById(long processId);

	}