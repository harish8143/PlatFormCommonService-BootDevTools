package com.epsoft.ezflow.program.repository;

import java.util.Collection;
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
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsStatusCount();
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false  and status.meta_status_definition = 'Success' order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsSuccessCount();
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false  and status.meta_status_definition = 'Failure' order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsFailureCount();
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false  and status.meta_status_definition = 'New' order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsNewCount();
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false  and status.meta_status_definition = 'Stopped' order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsStoppedCount();
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false  and status.meta_status_definition = 'Killed' order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsKilledCount();
	
	@Query(value = "SELECT activeVersion.bot_id, metaBot.bot_name, activeVersion.version, metaBot.department, category.category_name, metaBot.bot_type_id,\r\n"
			+ "status.meta_status_definition as bot_status, metaBot.description, activeVersion.created_by, activeVersion.created_at,activeVersion.last_submitted_at,activeVersion.version_new, activeVersion.bot_schedular_id, activeVersion.rpa_bot_diagram, metaBot.is_predefined\r\n"
			+ "FROM rpa_config_bot_environment_active_version as activeVersion\r\n"
			+ "inner join public.rpa_meta_bot_master as metaBot on activeVersion.bot_id=metaBot.bot_id\r\n"
			+ "left outer join category on metaBot.department=category.category_id\r\n"
			+ "inner join public.rpa_meta_status as status on status.meta_status_code=activeVersion.bot_run_status_id\r\n"
			+ "where metaBot.bot_delete_status =false  and status.meta_status_definition = 'Running' order by bot_id DESC", nativeQuery = true)
	List<Integer> fetchBotsRunningCount();
}
