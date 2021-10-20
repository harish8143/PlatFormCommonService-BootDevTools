package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.service.DashboardService;

import io.jsonwebtoken.lang.Collections;

@Service
public class DashboardServiceImpl implements DashboardService {

	@Autowired
	ProjectsRepository projectsRepository;

	List<Projects> projects;

	@Override
	public ResponseEntity<?> getAllProjectProgress() throws Exception {
		Map<String, Integer> resultSet = new HashMap<>();
		projects = projectsRepository.findAll();
		if (!Collections.isEmpty(projects)) {
			projects.forEach(project -> {
				resultSet.put(project.getProjectName(), project.getProjectPercentage());
			});
			return new ResponseEntity<Map<String, Integer>>(resultSet, HttpStatus.OK);
		}
		else {
			resultSet.put("Number of Projects Found : ", 0);
			return new ResponseEntity<Map<String, Integer>>(resultSet, HttpStatus.NO_CONTENT);
		}
	}

	@Override
	public ResponseEntity<?> getAllProjectStatus() throws Exception {
		Map<String, Long> resultSet = projectsRepository.findAll().stream()
										.collect(Collectors.groupingBy(Projects::getStatus, Collectors.counting()));

		return new ResponseEntity<Map<String, Long>>(resultSet, HttpStatus.OK);
	}

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

}
