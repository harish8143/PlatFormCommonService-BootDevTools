package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.DashboardMetrics;

@Repository
public interface DashboardMetricsRepo extends JpaRepository<DashboardMetrics, Long> {

	@Query(value = "select * from public.dashboard_metrics", nativeQuery = true)
	public List<DashboardMetrics> findDashboardMetricsList();

	@Query(value = "select * from public.dashboard_metrics where id =?1", nativeQuery = true)
	public DashboardMetrics fetchDataById(Long childId);

}
