package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicReference;
import java.time.temporal.ChronoUnit;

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

	//Project Completion Duration
	@Override
    public ResponseEntity<?> getProjectCompletionDuration(Long duration) throws Exception {
        Map<String, Long> resultSet = new HashMap<>();
        projects = projectsRepository.findAll();
        AtomicReference<Long> diff = new AtomicReference<>();
        if (!Collections.isEmpty(projects)) {
            projects.forEach(project -> {
                diff.set(ChronoUnit.DAYS.between(project.getStartDate().toInstant(), project.getEndDate().toInstant()));
                if (diff.get() <= duration) {
                    resultSet.put(project.getProjectName(), diff.get());
                }
            });
            return new ResponseEntity<>(resultSet, HttpStatus.OK);
        }
        return new ResponseEntity<>(null, HttpStatus.NO_CONTENT);
    }
	
	
	//Project Progress
	@Override
	public ResponseEntity<?> getProjectProgressByDuration(Long duration) throws Exception {
        Map<String, Integer> resultSet = new HashMap<>();
        projects = projectsRepository.findAll();
        if (!Collections.isEmpty(projects)) {
        	resultSet = projects.stream()
                    .filter(x -> ChronoUnit.DAYS.between(x.getLastModifiedTimestamp(), getCurrentTime()) <= duration)
                    .collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));

            System.out.println("resultSet = " + resultSet);
            return new ResponseEntity<>(resultSet, HttpStatus.OK);
        }
        return new ResponseEntity<Map<String, Integer>>(resultSet, HttpStatus.NO_CONTENT);
	}
	
	//Project Status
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
