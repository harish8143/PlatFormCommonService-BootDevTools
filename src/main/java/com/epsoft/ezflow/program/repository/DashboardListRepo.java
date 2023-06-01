package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.DashboardList;

@Repository
public interface DashboardListRepo extends JpaRepository<DashboardList, Long> {
	
	@Query(value = "select * from dashboard_list where LOWER(dashboard_name) = LOWER(?1) and created_by = ?2", nativeQuery = true)
	public List<DashboardList> findbyDashboardName(String dashboardName, String userEmail);
	
	
	@Modifying
	@Transactional
	@Query(value = "update dashboard_list set default_dashboard = false where created_by = ?1", nativeQuery = true)
	public void updateDefaultDashboard(String userEmail);
	
	@Query(value = "select * from dashboard_list where created_by = ?1 order by default_dashboard desc", nativeQuery = true)
	public List<DashboardList> findDashboardListByUser(String userEmail);
	
	@Transactional
	@Modifying
	@Query(value = " delete from dashboard_list where id = ?1", nativeQuery = true)
	public void deleteDashboardById(Long id);


	@Query(value = "select * from dashboard_list where created_by = ?1", nativeQuery = true)
	public List<DashboardList> findByUserEmail(String userEmail);

	@Query(value = "select * from dashboard_list where LOWER(dashboard_name) = LOWER(?1) and created_by = ?2", nativeQuery = true)
	public List<DashboardList> fetchByDashboardList(String dashboardName, String userEmail);
	
}
