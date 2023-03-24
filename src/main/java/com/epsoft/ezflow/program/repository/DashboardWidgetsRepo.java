package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.DashboardWidgets;

@Repository
public interface DashboardWidgetsRepo extends JpaRepository<DashboardWidgets, Long> {
	
	@Query(value = "select * from public.dashboard_widgets", nativeQuery = true)
	public List<DashboardWidgets> findDashboardWidgetsList();
	

}
