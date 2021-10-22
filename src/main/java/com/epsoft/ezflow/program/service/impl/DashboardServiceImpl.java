package com.epsoft.ezflow.program.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicReference;
import java.time.temporal.ChronoUnit;
import java.util.function.Predicate;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.ResourcesRepository;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.service.DashboardService;

import io.jsonwebtoken.lang.Collections;

@Service
public class DashboardServiceImpl implements DashboardService {

	@Autowired
	ProjectsRepository projectsRepository;
	@Autowired
	TasksRepository tasksRepository;
	@Autowired
	ResourcesRepository resourcesRepository;

	List<Projects> projects;

	// Project Completion Duration
	@Override
	public ResponseEntity<?> getProjectCompletionDuration(Long duration) throws Exception {
		Map<String, Long> resultSet = new HashMap<>();
		projects = projectsRepository.findAll();
		if (!Collections.isEmpty(projects)) {
			projects = projects.stream()
					.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
					.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()) <= duration)
					.collect(Collectors.toList());

			projects.forEach(project -> {
				resultSet.put(project.getProjectName(),
						ChronoUnit.DAYS.between(project.getStartDate().toInstant(), project.getEndDate().toInstant()));
			});
		}
		return new ResponseEntity<>(resultSet, HttpStatus.OK);
	}

	// Project Progress
	@Override
	public ResponseEntity<?> getProjectProgressByDuration(Long duration) throws Exception {
		Map<String, Integer> resultSet = new HashMap<>();
		projects = projectsRepository.findAll();
		if (!Collections.isEmpty(projects)) {
			resultSet = projects.stream()
					.filter(x -> x.getLastModifiedTimestamp() != null)
					.filter(x -> ChronoUnit.DAYS.between(x.getLastModifiedTimestamp(), getCurrentTime()) <= duration)
					.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));

			System.out.println("resultSet = " + resultSet);
		}
		return new ResponseEntity<>(resultSet, HttpStatus.OK);
	}

	// Project Status
	@Override
	public ResponseEntity<?> getAllProjectStatus() throws Exception {
		Map<String, Long> resultSet = projectsRepository.findAll().stream()
				.collect(Collectors.groupingBy(Projects::getStatus, Collectors.counting()));

		return new ResponseEntity<Map<String, Long>>(resultSet, HttpStatus.OK);
	}

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}
	
	//Effort Expenditure Analysis
	@Override
	public ResponseEntity<?> getEffortExpenditureAnalysis() throws Exception {
		Map<String, Long> resourceSet = new HashMap<>();
		Map<String, Long> resultSet = new HashMap<>();
		resourceSet = resourcesRepository.findAll().stream()
				.filter(resource -> resource.getResource() != null && resource.getTaskId()!=null)
				.collect(Collectors.toMap(Resources::getResource, Resources::getTaskId));
		
		resourceSet.forEach((resource, taskId) -> {
			Optional<Tasks> task = tasksRepository.findById(taskId);
			if(task.isPresent()) {
				Long hours = ChronoUnit.HOURS.between(task.get().getStartDate().toInstant(), task.get().getEndDate().toInstant());
				resultSet.put(resource, hours);
			}
		});
		return new ResponseEntity<>(resultSet, HttpStatus.OK);
	}

	// Upcoming Due Dates
	@Override
	public ResponseEntity<?> getUpcomingDueDates() throws Exception {
		Map<String, Date> resultset = new HashMap<>();
		Instant instant = getCurrentTime().toInstant(ZoneOffset.UTC);
		Predicate<Tasks> dueDeadline = task -> ChronoUnit.DAYS.between(task.getEndDate().toInstant(), instant) <= 5;
		
		resultset = tasksRepository.findAll().stream()
				.filter(task -> task.getEndDate() != null)
				.filter(dueDeadline)
				.collect(Collectors.toMap(Tasks::getTaskName, Tasks::getEndDate));

		return new ResponseEntity<>(resultset, HttpStatus.OK);
	}

}
