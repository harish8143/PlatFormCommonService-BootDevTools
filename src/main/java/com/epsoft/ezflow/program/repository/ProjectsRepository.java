package com.epsoft.ezflow.program.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Projects;

@Repository
public interface ProjectsRepository extends JpaRepository<Projects, String> {

	@Query(value = "select * from projects where project_name = ?1", nativeQuery = true)
	public Projects findbyProjectName(String projectName);

}

