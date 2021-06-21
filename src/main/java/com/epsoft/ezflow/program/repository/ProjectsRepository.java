package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Projects;

@Repository
public interface ProjectsRepository extends JpaRepository<Projects, Long> {

	@Query(value = "select * from projects where project_name = ?1", nativeQuery = true)
	public Projects findbyProjectName(String projectName);

	@Query(value = "select * from projects where program_id = ?1", nativeQuery = true)
	public List<Projects> findByProgramId(Long programId);

}

