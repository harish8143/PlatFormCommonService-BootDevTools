package com.epsoft.ezflow.program.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.aiotal.clientlib.multitenancy.multitenant.TenantContextHolder;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService{
	
	public static Logger LOGGER = Logger.getLogger(ProjectServiceImpl.class);
	
	@Autowired
	ProjectsRepository projectsRepository;

	@Override
	public Map<String, Object> saveProject(Projects project) {
		Map<String, Object> response = new HashMap<>();
		TenantContextHolder.setTenantId(Utils.getTenantId());
		try {
		Projects projects = projectsRepository.findbyProjectName(project.getProjectName());
		if(projects != null) {
			response.put("errorCode", ProgramErrorCodes.PROJECT_EXISTED.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.PROJECT_EXISTED.getErrorMsg());
			return response;
		}
		projectsRepository.save(project);
		response.put(Constants.MESSAGE, Constants.PROJECT_CREATED);
		}catch(Exception e) {
			e.printStackTrace();
			LOGGER.error("There is an error while creating program " +e.getMessage() );
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
			
		}
		return response;
	}

}
