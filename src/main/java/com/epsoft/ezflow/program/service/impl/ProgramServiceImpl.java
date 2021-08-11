package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.aiotal.clientlib.multitenancy.multitenant.TenantContextHolder;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.repository.ProgramsRepository;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.service.ProgramService;

@Service
@CacheConfig(cacheNames = "programCache")
public class ProgramServiceImpl implements ProgramService{
	
	public static Logger LOGGER = Logger.getLogger(ProgramServiceImpl.class);
	
	@Autowired
	ProgramsRepository programsRepository;

	@Autowired
	ProjectsRepository projectsRepository;
	
	
	@Caching(put= {@CachePut(value = "program", key = "#program.id") },
	         evict= {@CacheEvict(cacheNames = "projects", allEntries = true)})
	@Override
	public Map<String, Object> saveProgram(Programs program) {
		Map<String, Object> response = new HashMap<>();
		 String userName = Utils.getUserName();
		try {
		Programs programs = programsRepository.findbyProgram(program.getProgramName());
		if(programs != null) {
			response.put("errorCode", ProgramErrorCodes.PROGRAM_EXISTED.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.PROGRAM_EXISTED.getErrorMsg());
			return response;
		}
		program.setCreatedBy(userName);
		program.setDescription(program.getDescription());
		program.setLastModifiedBy(userName);
		program.setCreatedTimestamp(getCurrentTime());
		program.setLastModifiedTimestamp(getCurrentTime());
		Programs programid = programsRepository.save(program);
		response.put(Constants.MESSAGE, Constants.PROGRAM_CREATED);
		response.put("program", programid);
		}catch(Exception e) {
			e.printStackTrace();
			LOGGER.error("There is an error while creating program " +e.getMessage() );
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		return response;
	}

//	@Cacheable(cacheNames = "programs")
	@Override
	public List<Programs> fetchAll(String timezone) {
		List<Programs> programs = programsRepository.findAll();
		programs.forEach(p -> {		
		p.setType("Program");
		try {
			p.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(p.getLastModifiedTimestamp(), timezone));
			p.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(p.getCreatedTimestamp(), timezone));
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Error occured while converting timestamp");
		}
	});
		return programs;
	}

	public static LocalDateTime getCurrentTime() {
		 return LocalDateTime.now(ZoneId.of("UTC"));
	}
}
