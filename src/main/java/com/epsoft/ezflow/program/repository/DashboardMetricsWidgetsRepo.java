package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.DashboardMetricsWidgets;

@Repository
public interface DashboardMetricsWidgetsRepo extends JpaRepository<DashboardMetricsWidgets, Long> {
	
	@Transactional
	@Modifying
	@Query(value = " delete from dashboard_metrics_widgets where screen_id = ?1", nativeQuery = true)
	public void deleteDashboardBySceenId(Long id);

	@Query(value = " select * from dashboard_metrics_widgets where screen_id = ?1", nativeQuery = true)
	public List<DashboardMetricsWidgets> fetchMetricsAndWidgetsList(Long screenId);

	@Transactional
	@Modifying
	@Query(value = " delete from dashboard_metrics_widgets where id = ?1", nativeQuery = true)
	public void deleteDashboardMetricOrWidgetById(Long id);
	
	
	@Transactional
	@Modifying
	@Query(value = " delete from dashboard_metrics_widgets where screen_id = ?1", nativeQuery = true)
	public void deleteDashboardMetricsAndWidgets(Long screenId);

	@Query(value = " select * from dashboard_metrics_widgets where screen_id = ?1", nativeQuery = true)
	public List<DashboardMetricsWidgets> fetchMetricsAndWidgetsListBySceenId(Long screenId);
	
	
	@Transactional
	@Modifying
	@Query(value = " delete from dashboard_metrics_widgets where id = ?1", nativeQuery = true)
	public void deleteMetricOrWidget(Long id);

	
	@Query(value = "select bot_name from public.rpa_meta_bot_master where bot_id = ?1", nativeQuery = true)
	public Object findBotNameByBotId(int botId);
	
	@Query(value = "select process_id from so_config_process_scheduler where schedular_action_status = 'Running' GROUP BY process_id",nativeQuery = true)
	public List<Integer> fetchListofRunningProcessOf();

	@Query(value = "select process_id from so_config_process_scheduler where schedular_action_status = 'Running' and process_id =?1",nativeQuery = true)
	public Integer fetchProcessId(Integer eachInt);

	@Query(value = "select process_name from so_config_process_scheduler where schedular_action_status = 'Running' and process_id =?1",nativeQuery = true)
	public String fetchProcessName(Integer eachInt);

	@Query(value = "select next_run_time from so_config_process_scheduler where schedular_action_status = 'Running' and process_id =?1",nativeQuery = true)
	public String fetchNextRunTime(Integer eachInt);

	@Query(value = " select * from dashboard_metrics_widgets where type = 'widget' and screen_id = ?1", nativeQuery = true)
	public List<DashboardMetricsWidgets> fetchWidgetsListByScreenId(Long screenId);


}
