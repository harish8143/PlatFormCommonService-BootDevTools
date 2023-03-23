package com.epsoft.ezflow.program.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.epsoft.ezflow.program.model.Initiatives;
import com.epsoft.ezflow.program.model.ProjectRecentActivities;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.Status;
import com.epsoft.ezflow.program.model.Users;



public interface ProjectService {

	Map<String, Object> saveProject(Projects project,String timezone);

	Map<String, Object> updateProject(Projects projects);

	List<Object> fetchAll(String timezone, String roles, String name,String email);
	
	Map<String, Object> deleteProject(List<Projects> projects);

	Projects fetchResourcesByProjectId(Long projectId,String timezone) throws Exception;

	Map<String, Object> updateResources(Projects projects);

	List<Projects> getProjects(String timezone, String roles, String name, String email);

	Map<String, Object> saveProjectToProgram(Projects project, Long programId);

	Map<String, Object> deleteResourceByProjectId(Long projectId, String resource);

	Map<String, Object> deleteResourcesByProjectAndResource(List<Resources> resources);
	
	List<Status> fetchAllStatus();

	Map<String, Object> addProjectToexistingProgram(Long projectId, List<Long> projectids);

	List<Projects> getProjectsOld(String timezone);
	
	List<Users> getAllUsersByDept();

	List<Object> fetchAllByDept(String timezone, String roles, String name, String email);

	List<Initiatives> fetchAllInitiatives();

	int verifyUserRoleToCreateNewProject();

	Object getProjectsByProgramId(Long programId);

	List<Projects> fetchAllByProgramId(Long programId, String timezone) throws Exception;

	List<HashMap<String, Integer>> getQuickSnapshots(Long projectId) throws Exception;
	
	List<ProjectRecentActivities> getRecentActivities(Long projectId, String timezone);

}

