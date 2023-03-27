package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.ProjectRecentActivities;

@Repository
public interface ProjectRecentActivitiesRepo extends JpaRepository<ProjectRecentActivities, Long> {
	
	@Query(value = "SELECT * FROM project_recent_activities where project_id= ?1 order by last_modified_timestamp desc", nativeQuery = true)
	public  List<ProjectRecentActivities> getListRecentActivities(Long projectId);

}
