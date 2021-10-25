package com.epsoft.ezflow.program.service.impl;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

//import java.util.concurrent.atomic.AtomicReference;
import java.time.temporal.ChronoUnit;
import java.util.function.Predicate;
import java.util.ArrayList;
import java.util.Date;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.model.Process;
import com.epsoft.ezflow.program.repository.ProgramsRepository;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.ResourcesRepository;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.service.DashboardService;
import com.zaxxer.hikari.HikariDataSource;

import io.jsonwebtoken.lang.Collections;

@Service
public class DashboardServiceImpl implements DashboardService {

	@PersistenceContext(unitName = "entityManagerFactory")
	EntityManager entityManager;

	@Value("${environment}")
	String environment;

	@Value("${envusername}")
	String envusername;

	@Value("${envpassword}")
	String envpassword;

	@Value("${envdb}")
	String envdb;

	@Autowired
	ProjectsRepository projectsRepository;
	@Autowired
	TasksRepository tasksRepository;
	@Autowired
	ResourcesRepository resourcesRepository;
	@Autowired
	ProgramsRepository programsRepository;

	List<Projects> projects;

	// TODO - modify API to return the count bar on top of the Dashboard
	// Get Processes Changed
	@SuppressWarnings("unchecked")
	@Override
	public Long getProcessChanged() throws Exception {
//		Map<String, LocalDateTime> response = new HashMap<>();
		JdbcTemplate jdbcTemplate = new JdbcTemplate();
		jdbcTemplate.setDataSource(getDatasoureConfig());
		LocalDateTime now = getCurrentTime();
		int year = now.getYear();
		int month = now.getMonthValue();
		int day = now.getDayOfMonth();

		String query = "select process.modified_timestamp from bpmn_process_info process ";
		Query q = entityManager.createNativeQuery(query);
		List<Timestamp> list = q.getResultList();
		Long count = list.stream().map(timestamp -> timestamp.toLocalDateTime())
				.filter(date -> date.getYear() == year && date.getMonthValue() == month)
				.filter(date -> Math.abs(date.getDayOfMonth() - day) <= 7).collect(Collectors.counting());
		System.out.println("No.of processes changed: {}" + count);
		return count;
	}

	// Pending Approvals
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public ResponseEntity<?> getPendingApprovals(Long duration) throws Exception {
		JSONObject r = null;
		List<JSONObject> response = new ArrayList();
		JdbcTemplate jdbcTemplate = new JdbcTemplate();
		jdbcTemplate.setDataSource(getDatasoureConfig());

		// TODO - modify query to return only required objects filter by
		// modified_timestamp
		String query = "select process.bpmn_process_name, process.created_timestamp, process.created_by, process.bpmn_process_status from bpmn_process_info process ";
		Query q = entityManager.createNativeQuery(query);
		List<Object[]> list = q.getResultList();
		for (Object[] obj : list) {
			if (((String) obj[3]).equals("PENDING")) {
				r = new JSONObject();
				r.put("processName : ", (String) obj[0]);
				r.put("createdTimestamp : ", (Timestamp) obj[1]);
				r.put("createdBy : ", (String) obj[2]);
				response.add(r);
			}
		}
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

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
			resultSet = projects.stream().filter(x -> x.getLastModifiedTimestamp() != null)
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

	// TODO - Make second argument of resourceSet List<Long> to avoid Duplicate Key
	// Effort Expenditure Analysis
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public ResponseEntity<?> getEffortExpenditureAnalysis() throws Exception {
		List<Resources> resourceSet = new ArrayList();
		Map<String, Long> resultSet = new HashMap<>();

		resourceSet = resourcesRepository.findAll().stream()
				.filter(resource -> resource.getResource() != null && resource.getTaskId() != null)
				.collect(Collectors.toList());

		resourceSet.forEach(resource -> {
			Optional<Tasks> task = tasksRepository.findById(resource.getTaskId());
			if (task.isPresent()) {
				Long hours = ChronoUnit.HOURS.between(task.get().getStartDate().toInstant(),
						task.get().getEndDate().toInstant());
				if(!resultSet.containsKey(resource.getResource()))
					resultSet.put(resource.getResource(), hours);
				else {
					Long oldhours = resultSet.get(resource.getResource());
					resultSet.put(resource.getResource(), oldhours+hours);
				}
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

		resultset = tasksRepository.findAll().stream().filter(task -> task.getEndDate() != null).filter(dueDeadline)
				.collect(Collectors.toMap(Tasks::getTaskName, Tasks::getEndDate));

		return new ResponseEntity<>(resultset, HttpStatus.OK);
	}

	// TODO - Which table has the column process_group?
	// Top Efforts Spent
	public ResponseEntity<?> getTopEffortsSpent() throws Exception {
		return null;
	}

	//TODO - Send information about Pending Approvals
	// Activity Stream
	@SuppressWarnings({ "unchecked" })
	@Override
	public ResponseEntity<?> getActivityStream() throws Exception {
		List<Process> process = new ArrayList<>();
		Process p = null;
		JdbcTemplate jdbcTemplate = new JdbcTemplate();
		jdbcTemplate.setDataSource(getDatasoureConfig());
//		LocalDateTime now = getCurrentTime();

		// TODO - modify query to return only required objects filter by modified_timestamp
		String query = "select process.bpmn_process_name, process.bpmn_process_status, process.created_by, process.approver_name, process.review_comments from bpmn_process_info process ";
		Query q = entityManager.createNativeQuery(query);
		List<Object[]> list = q.getResultList();

		for (Object[] obj : list) {
			p = new Process();
			p.setProcessName((String) obj[0]);
			p.setStatus((String) obj[1]);
			p.setCreatedBy((String) obj[2]);
			p.setApproverName((String) obj[3]);
			p.setReviewComments((String) obj[4]);

			process.add(p);
		}
		return new ResponseEntity<>(process, HttpStatus.OK);
	}

	private HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + ":5432/" + envdb + "?currentSchema=public";
		ds.setJdbcUrl(url);
		ds.setSchema("public");
		ds.setDriverClassName("org.postgresql.Driver");
		return ds;
	}

}
