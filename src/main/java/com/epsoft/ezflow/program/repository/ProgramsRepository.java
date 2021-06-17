package com.epsoft.ezflow.program.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Programs;

@Repository
public interface ProgramsRepository extends JpaRepository<Programs, String>{

	@Query(value="select * from programs where program_name = ?1", nativeQuery = true)
	public Programs findbyProgram(String programName);

}
