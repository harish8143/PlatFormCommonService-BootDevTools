package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.ProgramDetails;
import com.epsoft.ezflow.program.model.Programs;

@Repository
public interface ProgramsRepository extends JpaRepository<Programs, Long> {

	@Query(value = "select * from programs where program_name = ?1", nativeQuery = true)
	public Programs findbyProgram(String programName);

	@Query(value = "select * from programs where created_by = ?1", nativeQuery = true)
	public List<Programs> findByName(String name);

	@Query(value = "select * from programs where created_by = ?1 and process IN (?2)", nativeQuery = true)
	public List<Programs> findByNameAndProcess(String name, List<String> processes);
	
	@Query(value = "SELECT count(*) FROM programs where created_by =?1", nativeQuery = true)
	public int getCreatedProgramCount(String userName);


}
