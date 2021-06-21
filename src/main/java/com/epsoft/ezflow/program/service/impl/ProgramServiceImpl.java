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
import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.repository.ProgramsRepository;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.service.ProgramService;

@Service
public class ProgramServiceImpl implements ProgramService{
	
	public static Logger LOGGER = Logger.getLogger(ProgramServiceImpl.class);
	
	@Autowired
	ProgramsRepository programsRepository;

	@Autowired
	ProjectsRepository projectsRepository;
	@Override
	public Map<String, Object> saveProgram(Programs program) {
		Map<String, Object> response = new HashMap<>();
		System.out.println("ID " +Utils.getTenantId());
		//TenantContextHolder.setTenantId(Utils.getTenantId());
		try {
		Programs programs = programsRepository.findbyProgram(program.getProgramName());
		if(programs != null) {
			response.put("errorCode", ProgramErrorCodes.PROGRAM_EXISTED.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.PROGRAM_EXISTED.getErrorMsg());
			return response;
		}
		programsRepository.save(program);
		response.put(Constants.MESSAGE, Constants.PROGRAM_CREATED);
		}catch(Exception e) {
			e.printStackTrace();
			LOGGER.error("There is an error while creating program " +e.getMessage() );
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		return response;
	}

	@Override
	public List<Programs> fetchAll() {
		TenantContextHolder.setTenantId(Utils.getTenantId());
		List<Programs> programs = programsRepository.findAll();
		programs.forEach(p -> {
			
		p.setType("Program");
	});
		return programs;
	}

}
