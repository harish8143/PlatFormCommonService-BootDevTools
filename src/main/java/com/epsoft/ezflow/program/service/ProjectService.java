package com.epsoft.ezflow.program.service;

import java.util.List;
import java.util.Map;

import com.epsoft.ezflow.program.model.Projects;


public interface ProjectService {

	Map<String, Object> saveProject(Projects project);

	Map<String, Object> updateProject(Projects projects);

	List<Projects> fetchAll();
	
	Map<String, Object> deleteProject(Projects project);

	List<Projects> fetchAllByProgramId(Long programId);

}

