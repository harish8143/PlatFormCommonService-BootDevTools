package com.epsoft.ezflow.program.service.impl;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import lombok.extern.log4j.Log4j2;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.ResponseCode;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Category;
import com.epsoft.ezflow.program.model.DashboardList;
import com.epsoft.ezflow.program.model.DashboardMetrics;
import com.epsoft.ezflow.program.model.DashboardMetricsWidgets;
import com.epsoft.ezflow.program.model.DashboardWidgets;
import com.epsoft.ezflow.program.model.Process;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.TaskDueDate;
import com.epsoft.ezflow.program.model.TaskHistory;
import com.epsoft.ezflow.program.model.TaskProgress;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.model.Users;
import com.epsoft.ezflow.program.repository.BpmnProcessInfoRepo;
import com.epsoft.ezflow.program.repository.CategoryRepository;
import com.epsoft.ezflow.program.repository.DashboardListRepo;
import com.epsoft.ezflow.program.repository.DashboardMetricsRepo;
import com.epsoft.ezflow.program.repository.DashboardMetricsWidgetsRepo;
import com.epsoft.ezflow.program.repository.DashboardWidgetsRepo;
import com.epsoft.ezflow.program.repository.ProgramsRepository;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.ResourcesRepository;
import com.epsoft.ezflow.program.repository.TaskHistoryRepo;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.repository.UserCategoryRepo;
import com.epsoft.ezflow.program.service.DashboardService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import io.jsonwebtoken.lang.Collections;

@Service
@Log4j2
@Configuration
@RefreshScope
public class DashboardServiceImpl implements DashboardService {
	
	private static final Logger LOG = null;

	public static Logger LOGGER = LogManager.getLogger(DashboardServiceImpl.class);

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
	BpmnProcessInfoRepo bpmnProcessInfoRepo;

	@Autowired
	CategoryRepository categoryRepo;
	@Autowired
	ProjectsRepository projectsRepository;
	@Autowired
	TasksRepository tasksRepository;
	@Autowired
	ResourcesRepository resourcesRepository;
	@Autowired
	ProgramsRepository programsRepository;
	@Autowired
	TaskHistoryRepo taskHistoryRepository;
	
	@Autowired
	DashboardListRepo dashboardListRepo;
	
	@Autowired
	DashboardMetricsRepo dashboardMetricsRepo;
	
	@Autowired
	DashboardWidgetsRepo dashboardWidgetsRepo;
	
	@Autowired
	DashboardMetricsWidgetsRepo dashboardMetricsWidgetsRepo;
	
	@Autowired
	UserCategoryRepo userCategoryRepo;

	List<Projects> projects;
	
	

	// Get Projects, Tasks and Processes
	@Override
	public HashMap<String, Integer> getProjectsTasksProcessChanged(String roles, String name, String email)
			throws Exception {

		HashMap<String, Integer> map = new HashMap<>();
		if (roles != null && roles.contains("Process Owner")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email,
					processNames);
			List<Long> projectids = new ArrayList<>();
			map.put("Total Projects", projects.size());
			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			map.put("Tasks", tasksRepository.findByList(projectids).intValue());
			List<String> processlist = projects.stream().map(project -> project.getProcess()).distinct().collect(Collectors.toList());
			map.put("Processes", processlist.size());

		} else if (roles != null && roles.contains("Process Architect")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			List<Long> projectids = new ArrayList<>();
			map.put("Total Projects", projects.size());
			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			map.put("Tasks", tasksRepository.findByList(projectids).intValue());
			List<String> processlist = projects.stream().map(project -> project.getProcess()).distinct().collect(Collectors.toList());
			map.put("Processes", processlist.size());

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
			List<Long> projectids = new ArrayList<>();
			map.put("Total Projects", projects.size());
			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			map.put("Tasks", tasksRepository.findByList(projectids).intValue());
			List<String> processlist = projects.stream().map(project -> project.getProcess()).distinct().collect(Collectors.toList());
			map.put("Processes", processlist.size());
		}
		return map;
	}

	// Pending Approvals
	// TODO - Change this to bpmn_approval_workflow - Since this table doesn't have
	// info about created_by and created_timestamp - TBD
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public ResponseEntity<?> getPendingApprovals(String name, String roles, String email, String duration)
			throws Exception {
		JSONObject r = null;
		List<JSONObject> response = new ArrayList();
		JdbcTemplate jdbcTemplate = new JdbcTemplate();
		javax.sql.DataSource datasource = getDatasoureConfig();
		jdbcTemplate.setDataSource(getDatasoureConfig());
		if (roles != null && (roles.contains("Process Owner") || roles.contains("Process Architect"))) {
			String query = "select process.bpmn_process_name, process.created_timestamp, process.created_by, process.bpmn_process_status, process.modified_timestamp from bpmn_process_info process where process.approver_email = "
					+ "'" + email + "'" +  " and active = true";
			Query q = entityManager.createNativeQuery(query);
			List<Object[]> list = q.getResultList();
			if (duration.equalsIgnoreCase("all")) {
				for (Object[] obj : list) {
					if (((String) obj[3]).equals("PENDING")) {
						r = new JSONObject();
						r.put("Process Name", (String) obj[0]);
						r.put("Created Date", (Timestamp) obj[1]);
						r.put("Submitted by", (String) obj[2]);
						response.add(r);
					}
				}
			} else {
				for (Object[] obj : list) {
					if (((String) obj[3]).equals("PENDING")
							&& ChronoUnit.DAYS.between(((Timestamp) obj[4]).toLocalDateTime(),
									getCurrentTime()) < Integer.parseInt(duration)) {
						r = new JSONObject();
						r.put("Process Name", (String) obj[0]);
						r.put("Created Date", (Timestamp) obj[1]);
						r.put("Submitted by", (String) obj[2]);
						response.add(r);
					}
				}
			}
		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			String query = "select process.bpmn_process_name, process.created_timestamp, process.created_by, process.bpmn_process_status, process.modified_timestamp, process.approver_name from bpmn_process_info process  where process.user_email = ?1 and active = true";
			Query q = entityManager.createNativeQuery(query);
			q.setParameter(1, email);
			List<Object[]> list = q.getResultList();
			if (duration.equalsIgnoreCase("all")) {
				for (Object[] obj : list) {
					if (((String) obj[3]).equals("PENDING")) {
						r = new JSONObject();
						r.put("Process Name", (String) obj[0]);
						r.put("Created Date", (Timestamp) obj[1]);
						r.put("Submitted by", (String) obj[2]);
						r.put("Approver Name", (String) obj[5]);
						response.add(r);
					}
				}
			} else {
				for (Object[] obj : list) {
					if (((String) obj[3]).equals("PENDING")
							&& ChronoUnit.DAYS.between(((Timestamp) obj[4]).toLocalDateTime(),
									getCurrentTime()) < Integer.parseInt(duration)) {
						r = new JSONObject();
						r.put("Process Name", (String) obj[0]);
						r.put("Created Date", (Timestamp) obj[1]);
						r.put("Submitted by", (String) obj[2]);
						r.put("Approver Name", (String) obj[5]);
						response.add(r);
					}
				}
			}

		}
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// Project Completion Duration
	@Override
	public ResponseEntity<?> getProjectCompletionDuration(String duration, String roles, String name, String email)
			throws Exception {
		Map<String, Long> resultSet = new HashMap<>();
		if (roles != null && roles.contains("Process Owner")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository
					.findByNameAndResourceAndCategoryAndOwner(name, email, processNames).stream()
					.filter(project -> project.getStatus().equals("Closed")).collect(Collectors.toList());

			if (duration.equalsIgnoreCase("all")) {
				projects.forEach(project -> {
					resultSet.put(project.getProjectName(), ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()));
				});
			} else {
				if (!Collections.isEmpty(projects)) {
					if (duration.equalsIgnoreCase("90")) {
						projects = projects.stream()
								.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
								.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
										project.getEndDate().toInstant()) >= Integer.parseInt(duration))
								.collect(Collectors.toList());
					}
				} else {
					projects = projects.stream()
							.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
							.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
									project.getEndDate().toInstant()) <= Integer.parseInt(duration))
							.collect(Collectors.toList());

				}
				projects.forEach(project -> {
					resultSet.put(project.getProjectName(), ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()));
				});
			}

		} else if (roles != null && roles.contains("Process Architect")) {

			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames).stream()
					.filter(project -> project.getStatus().equals("Closed")).collect(Collectors.toList());

			if (duration.equalsIgnoreCase("all")) {
				projects.forEach(project -> {
					resultSet.put(project.getProjectName(), ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()));
				});
			} else {
				if (!Collections.isEmpty(projects)) {
					if (duration.equalsIgnoreCase("90")) {
						projects = projects.stream()
								.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
								.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
										project.getEndDate().toInstant()) >= Integer.parseInt(duration))
								.collect(Collectors.toList());
					}
				} else {
					projects = projects.stream()
							.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
							.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
									project.getEndDate().toInstant()) <= Integer.parseInt(duration))
							.collect(Collectors.toList());
				}
				projects.forEach(project -> {
					resultSet.put(project.getProjectName(), ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()));
				});
			}

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames).stream()
					.filter(project -> project.getStatus().equals("Closed")).collect(Collectors.toList());

			if (duration.equalsIgnoreCase("all")) {
				projects.forEach(project -> {
					resultSet.put(project.getProjectName(), ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()));
				});
			} else {
				if (!Collections.isEmpty(projects)) {
					if (duration.equalsIgnoreCase("90")) {
						projects = projects.stream()
								.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
								.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
										project.getEndDate().toInstant()) >= Integer.parseInt(duration))
								.collect(Collectors.toList());
					}
				} else {
					projects = projects.stream()
							.filter(project -> project.getStartDate() != null && project.getEndDate() != null)
							.filter(project -> ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
									project.getEndDate().toInstant()) <= Integer.parseInt(duration))
							.collect(Collectors.toList());
				}
				projects.forEach(project -> {
					resultSet.put(project.getProjectName(), ChronoUnit.DAYS.between(project.getStartDate().toInstant(),
							project.getEndDate().toInstant()));
				});
			}

		}
		return new ResponseEntity<>(resultSet, HttpStatus.OK);
	}

	// Project Progress
	@Override
	public ResponseEntity<?> getProjectProgressByDuration(String duration, String roles, String name, String email)
			throws Exception {
		Map<String, Integer> resultSet = new HashMap<>();

		if (roles != null && roles.contains("Process Owner")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email,
					processNames);
			if (duration.equalsIgnoreCase("all")) {
				if (!Collections.isEmpty(projects)) {
					resultSet = projects.stream()
							.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));
				}
			} else {
				if (!Collections.isEmpty(projects)) {

					resultSet = projects.stream().filter(x -> x.getCreatedTimestamp() != null)
							.filter(x -> ChronoUnit.DAYS.between(x.getCreatedTimestamp(), getCurrentTime()) <= Integer
									.parseInt(duration))
							.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));
				}
			}

		} else if (roles != null && roles.contains("Process Architect")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			if (duration.equalsIgnoreCase("all")) {
				if (!Collections.isEmpty(projects)) {
					resultSet = projects.stream()
							.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));
				}
			} else {
				if (!Collections.isEmpty(projects)) {

					resultSet = projects.stream().filter(x -> x.getCreatedTimestamp() != null)
							.filter(x -> ChronoUnit.DAYS.between(x.getCreatedTimestamp(), getCurrentTime()) <= Integer
									.parseInt(duration))
							.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));
				}

			}

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
			if (duration.equalsIgnoreCase("all")) {
				if (!Collections.isEmpty(projects)) {
					resultSet = projects.stream()
							.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));
				}
			} else {
				if (!Collections.isEmpty(projects)) {

					resultSet = projects.stream().filter(x -> x.getCreatedTimestamp() != null)
							.filter(x -> ChronoUnit.DAYS.between(x.getCreatedTimestamp(), getCurrentTime()) <= Integer
									.parseInt(duration))
							.collect(Collectors.toMap(Projects::getProjectName, Projects::getProjectPercentage));
				}

			}

		}
		return new ResponseEntity<>(resultSet, HttpStatus.OK);
	}

	@Override
	public ResponseEntity<?> getAllTasksProgressByDuration(String duration, String roles, String name, String email) 
	{
		List<TaskProgress> resultSet = new ArrayList<>();
		List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
		List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
		List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
		List<Long> projectids = new ArrayList<>();
		projects.forEach(project -> {
			projectids.add(project.getId());
		});
		List<Tasks> tasks = tasksRepository.findTasksByList(projectids);
		if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			if (duration.equalsIgnoreCase("all")) {
				if (!Collections.isEmpty(tasks)) {
					 resultSet = tasks.stream()
							.filter(x -> x.getCreatedTimestamp() != null && x.getResources().equalsIgnoreCase(email))
							.map(x-> new TaskProgress(x.getId(),x.getTaskName(),x.getPercentageComplete())).collect(Collectors.toList());
					log.debug("resultSet = " + resultSet);
				}
			} else {
				if (!Collections.isEmpty(tasks)) {
					 resultSet = tasks.stream()
							.filter(x -> x.getCreatedTimestamp() != null && x.getResources().equalsIgnoreCase(email))
							.filter(x -> ChronoUnit.DAYS.between(x.getCreatedTimestamp(), getCurrentTime()) <= Integer
									.parseInt(duration))
							.map(x-> new TaskProgress(x.getId(),x.getTaskName(),x.getPercentageComplete())).collect(Collectors.toList());

					log.debug("resultSet = " + resultSet);
				}
			}
			return new ResponseEntity<>(resultSet, HttpStatus.OK);
		} else {
			return null;
		}
	}

	// Project Status
	@Override
	public ResponseEntity<?> getAllProjectStatus(String roles, String name, String email) throws Exception {
		Map<String, Long> resultSet = new HashMap<>();
		if (roles != null && roles.contains("Process Owner")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			resultSet = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email, processNames).stream()
					.collect(Collectors.groupingBy(Projects::getStatus, Collectors.counting()));

		} else if (roles != null && roles.contains("Process Architect")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			resultSet = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames).stream()
					.collect(Collectors.groupingBy(Projects::getStatus, Collectors.counting()));

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			resultSet = projectsRepository.findByResourceAndCategory(email, processNames).stream()
					.collect(Collectors.groupingBy(Projects::getStatus, Collectors.counting()));

		}
		return new ResponseEntity<Map<String, Long>>(resultSet, HttpStatus.OK);
	}

	@Override
	public ResponseEntity<?> getAllTaskStatus(String roles, String name, String email) {

		if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
			List<Long> projectids = new ArrayList<>();
			projects.forEach(project -> {
				projectids.add(project.getId());
			});

			Map<String, Long> resultSet = tasksRepository.findTasksByList(projectids).stream()
					.filter(x -> x.getResources().equalsIgnoreCase(email))
					.collect(Collectors.groupingBy(Tasks::getStatus, Collectors.counting()));
			return new ResponseEntity<Map<String, Long>>(resultSet, HttpStatus.OK);
		} else {
			return null;
		}
	}

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

	// Effort Expenditure Analysis
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public ResponseEntity<?> getEffortExpenditureAnalysis(String roles, String name, String email) throws Exception {

		if (roles != null && ((roles.contains("Process Owner")) || (roles.contains("Process Architect")))) {
			HashMap<String, Long> finalresultSet = new HashMap<>();
			List<Resources> resourceSet = new ArrayList();
			HashMap<String, Long> resultSet = new HashMap<>();
			List<String> categoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(categoryList);
			List<Projects> projects = new ArrayList();
			HashMap<String, Long> intermediateResult = new HashMap<>();

			if (roles.contains("Process Owner")) {
				projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email, processNames);
			} else if (roles.contains("Process Architect")) {
				projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			}

			List<Long> projectids = new ArrayList<>();
			List<Long> taskids = new ArrayList<>();

			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			List<Tasks> tasks = tasksRepository.findAllTasksByList(projectids);
			tasks.forEach(task -> {
				taskids.add(task.getId());
			});
			//resourceSet = resourcesRepository.findByTaskIds(taskids);

			taskids.forEach(taskid -> {
				Tasks task = tasksRepository.findByTaskidAndStatus(taskid);
				if (null != task) {
					Long daysSpent = ChronoUnit.DAYS.between(task.getStartDate().toInstant(),
							task.getEndDate().toInstant());
					if (!resultSet.containsKey(task.getResources()))
						resultSet.put(task.getResources(), daysSpent);
					else {
						Long currentEffortInDays = resultSet.get(task.getResources());
						resultSet.put(task.getResources(), currentEffortInDays + daysSpent);
					}
				}
			});
			
			HashMap<String, String> nameset = new HashMap<>();

			JdbcTemplate jdbcTemplate = new JdbcTemplate();
			jdbcTemplate.setDataSource(getDatasoureConfig());
			String query = "select * from public.users where tenant_id = " + "'" + Utils.getTenantId() + "'";
			List<Users> userList = jdbcTemplate.query(query, new BeanPropertyRowMapper<Users>(Users.class));
			userList.forEach(x-> {
				if(null!= x.getLastName()){
				nameset.put(x.getUserId(), x.getFirstName() + " " + x.getLastName());
				}else {
					nameset.put(x.getUserId(), x.getFirstName());
				}
			});

			resultSet.forEach((key, value) -> {
				String nameOfResource = nameset.get(key);
				intermediateResult.put(nameOfResource, value);

			});

			// if (resultSet.entrySet().size() < 10) {
			finalresultSet = intermediateResult.entrySet().stream()
					.sorted(java.util.Collections.reverseOrder(Map.Entry.comparingByValue())).collect(Collectors
							.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
			/*
			 * } else { finalresultSet = resultSet.entrySet().stream()
			 * .sorted(java.util.Collections.reverseOrder(Map.Entry.comparingByValue())).
			 * limit(10) .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
			 * (e1, e2) -> e1, LinkedHashMap::new));
			 * 
			 * }
			 */
			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);
		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			return null;
		} else {
			return null;
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public ResponseEntity<?> gettotalEffortExpenditure(String roles, String name, String email) {
		List<Resources> resourceSet = new ArrayList();
		HashMap<String, Long> resultSet = new HashMap<>();
		HashMap<String, Long> finalresultSet = new HashMap<>();
		if (roles != null && roles.contains("Process Owner")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email,
					processNames);
			List<Long> projectids = new ArrayList<>();
			List<Long> taskids = new ArrayList<>();

			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			List<Tasks> tasks = tasksRepository.findAllTasksByList(projectids);
			tasks.forEach(task -> {
				taskids.add(task.getId());
			});
			//resourceSet = resourcesRepository.findByTaskIds(taskids);

			taskids.forEach(taskid -> {
				Tasks task = tasksRepository.findByTaskidAndStatus(taskid);
				if (null != task) {
					Long currentEffort = ChronoUnit.DAYS.between(task.getStartDate().toInstant(),
							task.getEndDate().toInstant());
					if (!resultSet.containsKey(task.getResources()))
						resultSet.put(task.getResources(), currentEffort);
					else {
						Long previousEffort = resultSet.get(task.getResources());
						resultSet.put(task.getResources(), previousEffort + currentEffort);
					}
				}
			});
			Long i = 0L;
			for (Entry<String, Long> entry : resultSet.entrySet()) {
				i = i + resultSet.get(entry.getKey());
			}

			finalresultSet.put("Total Resources", (long) resultSet.entrySet().size());
			finalresultSet.put("Total Days", i);
			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);
		} else if (roles != null && roles.contains("Process Architect")) {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			List<Long> projectids = new ArrayList<>();
			List<Long> taskids = new ArrayList<>();

			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			List<Tasks> tasks = tasksRepository.findAllTasksByList(projectids);
			tasks.forEach(task -> {
				taskids.add(task.getId());
			});
			resourceSet = resourcesRepository.findByTaskIds(taskids);

			resourceSet.forEach(resource -> {
				Tasks task = tasksRepository.findByTaskidAndStatus(resource.getTaskId());
				if (null != task) {
					Long currentEffort = ChronoUnit.DAYS.between(task.getStartDate().toInstant(),
							task.getEndDate().toInstant());
					if (!resultSet.containsKey(resource.getResource()))
						resultSet.put(resource.getResource(), currentEffort);
					else {
						Long previousEffort = resultSet.get(resource.getResource());
						resultSet.put(resource.getResource(), previousEffort + currentEffort);
					}
				}
			});
			Long i = 0L;
			for (Entry<String, Long> entry : resultSet.entrySet()) {
				i = i + resultSet.get(entry.getKey());
			}

			finalresultSet.put("Total Resources", (long) resultSet.entrySet().size());
			finalresultSet.put("Total Days", i);
			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);
		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {

			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
			List<Long> projectids = new ArrayList<>();
			List<Long> taskids = new ArrayList<>();

			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			projects.forEach(project -> {

				Long efforts = tasksRepository.findAllTasksByprojectId(project.getId()).stream()
						.filter(x -> ("In progress".equalsIgnoreCase(x.getStatus())
								|| "Done".equalsIgnoreCase(x.getStatus())) && x.getResources().equalsIgnoreCase(email))
						.mapToLong(
								i -> ChronoUnit.DAYS.between(i.getStartDate().toInstant(), i.getEndDate().toInstant()))
						.sum();
				resultSet.put(project.getProjectName(), efforts);
			});

			Long i = 0L;
			for (Entry<String, Long> entry : resultSet.entrySet()) {
				i = i + resultSet.get(entry.getKey());
			}

			finalresultSet.put("Total Projects", (long) resultSet.entrySet().size());
			finalresultSet.put("Total Days", i);
			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);

		} else {
			return null;
		}
	}

	//Top Efforts Spent
	@Override
	public ResponseEntity<?> gettopEffortsSpent(String roles, String name, String email) {
		HashMap<String, Long> resultSet = new HashMap<>();
		List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
		List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);

		HashMap<String, Long> finalresultSet = new HashMap<>();
		if (roles != null && roles.contains("Process Owner")) {
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email,
					processNames);
			List<Long> projectids = new ArrayList<>();

			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			projects.forEach(project -> {

				Long efforts = tasksRepository.findAllTasksByprojectId(project.getId()).stream().filter(
						x -> "In progress".equalsIgnoreCase(x.getStatus()) || "Done".equalsIgnoreCase(x.getStatus()))
						.mapToLong(
								i -> ChronoUnit.DAYS.between(i.getStartDate().toInstant(), i.getEndDate().toInstant()))
						.sum();
				resultSet.put(project.getProjectName(), efforts);
			});

			finalresultSet = resultSet.entrySet().stream()
					.sorted(java.util.Collections.reverseOrder(Map.Entry.comparingByValue())).collect(Collectors
							.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
			
			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);
		} else if (roles != null && roles.contains("Process Architect")) {
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			List<Long> projectids = new ArrayList<>();
			projects.forEach(project -> {
				projectids.add(project.getId());
			});

			projects.forEach(project -> {
				Long efforts = tasksRepository.findAllTasksByprojectId(project.getId()).stream().filter(
						x -> "In progress".equalsIgnoreCase(x.getStatus()) || "Done".equalsIgnoreCase(x.getStatus()))
						.mapToLong(
								i -> ChronoUnit.DAYS.between(i.getStartDate().toInstant(), i.getEndDate().toInstant()))
						.sum();
				resultSet.put(project.getProjectName(), efforts);
			});

			finalresultSet = resultSet.entrySet().stream()
					.sorted(java.util.Collections.reverseOrder(Map.Entry.comparingByValue())).collect(Collectors
							.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {
			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
			List<Long> projectids = new ArrayList<>();
			projects.forEach(project -> {
				projectids.add(project.getId());
			});

			projects.forEach(project -> {

				Long efforts = tasksRepository.findAllTasksByprojectId(project.getId()).stream()
						.filter(x -> ("In progress".equalsIgnoreCase(x.getStatus())
								|| "Done".equalsIgnoreCase(x.getStatus())) && x.getResources().equalsIgnoreCase(email))
						.mapToLong(
								i -> ChronoUnit.DAYS.between(i.getStartDate().toInstant(), i.getEndDate().toInstant()))
						.sum();
				resultSet.put(project.getProjectName(), efforts);
			});

			// if (resultSet.entrySet().size() < 10) {
			finalresultSet = resultSet.entrySet().stream()
					.sorted(java.util.Collections.reverseOrder(Map.Entry.comparingByValue())).collect(Collectors
							.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
			/*
			 * } else { finalresultSet = resultSet.entrySet().stream()
			 * .sorted(java.util.Collections.reverseOrder(Map.Entry.comparingByValue())).
			 * limit(10) .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
			 * (e1, e2) -> e1, LinkedHashMap::new));
			 * 
			 * }
			 */

			return new ResponseEntity<>(finalresultSet, HttpStatus.OK);
		}
		return null;
	}

	// Upcoming Due Dates
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public ResponseEntity<?> getUpcomingDueDates(String roles, String name, String email) throws Exception 
	{
		List<TaskDueDate> resultset = new ArrayList<>();
		Map<String, Date> projectSet = new HashMap<>();
		JSONObject r = null;
		List<JSONObject> response = new ArrayList();
		Instant instant = getCurrentTime().toInstant(ZoneOffset.UTC);
		Predicate<Tasks> TasksDueDeadline = task -> ChronoUnit.DAYS.between(task.getEndDate().toInstant(),
				instant) <= 5;
		Predicate<Projects> ProjectsDueDeadline = project -> ChronoUnit.DAYS.between(project.getEndDate().toInstant(),
				instant) <= 5;

		List<String> categoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
		List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(categoryList);

		if (roles != null && roles.contains("Process Owner")) {
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email,
					processNames);
			List<Long> projectids = new ArrayList<>();
			projects.forEach(project -> {
				projectids.add(project.getId());
			});

			resultset = tasksRepository.findByProjects(projectids).stream().filter(task->!task.getStatus().contains("Done")).filter(task -> task.getEndDate() != null)
					.filter(TasksDueDeadline).map(x-> new TaskDueDate(x.getTaskName(),x.getEndDate())).collect(Collectors.toList());
			projectSet = projects.stream().filter(project -> project.getEndDate() != null).filter(ProjectsDueDeadline)
					.collect(Collectors.toMap(Projects::getProjectName, Projects::getEndDate));

		} else if (roles != null && roles.contains("Process Architect")) {
			List<Projects> projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
			List<Long> projectids = new ArrayList<>();
			projects.forEach(project -> {
				projectids.add(project.getId());
			});

			resultset = tasksRepository.findByProjects(projectids).stream().filter(task->!task.getStatus().contains("Done")).filter(task -> task.getEndDate() != null)
					.filter(TasksDueDeadline).map(x-> new TaskDueDate(x.getTaskName(),x.getEndDate())).collect(Collectors.toList());
			projectSet = projects.stream().filter(project -> project.getEndDate() != null).filter(ProjectsDueDeadline)
					.collect(Collectors.toMap(Projects::getProjectName, Projects::getEndDate));

		} else if (roles != null && (roles.contains("RPA Developer") || roles.contains("Process Analyst"))) {

			List<Projects> projects = projectsRepository.findByResourceAndCategory(email, processNames);
			List<Long> projectids = new ArrayList<>();
			projects.forEach(project -> {
				projectids.add(project.getId());
			});

			resultset = tasksRepository.findByProjects(projectids).stream().filter(task->!task.getStatus().contains("Done"))
					.filter(task -> task.getEndDate() != null && task.getResources().equalsIgnoreCase(email))
					.filter(TasksDueDeadline).map(x-> new TaskDueDate(x.getTaskName(),x.getEndDate())).collect(Collectors.toList());
			projectSet = projects.stream().filter(project -> project.getEndDate() != null).filter(ProjectsDueDeadline)
					.collect(Collectors.toMap(Projects::getProjectName, Projects::getEndDate));
		}
		if (!resultset.isEmpty()) {
			for (TaskDueDate entry : resultset) {
				r = new JSONObject();
				r.put("Task Name", entry.getTaskName());
				r.put("End Date", entry.getEndDate());
				r.put("Type", "task");
				response.add(r);
			}
		}

		if (!projectSet.isEmpty()) {
			for (Map.Entry<String, Date> entry : projectSet.entrySet()) {
				r = new JSONObject();
				r.put("Project Name", entry.getKey());
				r.put("End Date", entry.getValue());
				r.put("Type", "project");
				response.add(r);
			}
		}
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// Activity Stream
	@SuppressWarnings({ "unchecked" })
	@Override
	public ResponseEntity<?> getActivityStream(String name, String email, String roles, String duration)
			throws Exception {
		JSONObject r = null;
		List<JSONObject> response = new ArrayList<>();

		if (!(roles != null && ((roles.contains("Process Owner")) || (roles.contains("Process Analyst"))))) {
			return new ResponseEntity<>("role not found or Invalid Role", HttpStatus.BAD_REQUEST);
		} else {
			List<String> catgoryList = categoryRepo.getCategoryNameById(Utils.getDepartments());
			List<String> processNames = bpmnProcessInfoRepo.getProcessNameByCategory(catgoryList);
			List<Projects> projects = new ArrayList<>();
			List<Long> projectids = new ArrayList<>();
			List<Long> taskids = new ArrayList<>();
			String query = "";

			JdbcTemplate jdbcTemplate = new JdbcTemplate();
			jdbcTemplate.setDataSource(getDatasoureConfig());

			if (roles.contains("Process Owner")) {
				projects = projectsRepository.findByNameAndResourceAndCategoryAndOwner(name, email, processNames);
				query = "select process.bpmn_process_name, process.bpmn_process_status, process.created_by, process.review_comments, process.modified_timestamp from bpmn_process_info process where process.approver_email = "
						+ "'" + email + "'";
			} else {

				projects = projectsRepository.findByNameAndResourceAndCategory(name, email, processNames);
				query = "select process.bpmn_process_name, process.bpmn_process_status, process.created_by, process.review_comments, process.modified_timestamp from bpmn_process_info process where process.created_by = "
						+ "'" + name + "'";
			}

			projects.forEach(project -> {
				projectids.add(project.getId());
			});
			List<Tasks> tasks = tasksRepository.findAllTasksByList(projectids);
			tasks.forEach(task -> {
				taskids.add(task.getId());
			});

			List<TaskHistory> taskHistories = taskHistoryRepository.findAllTasksHistoryByTaskId(taskids);
			if (!duration.equalsIgnoreCase("all")) {
				taskHistories = taskHistories.stream().filter(t -> ChronoUnit.DAYS.between(t.getLastModifiedTimestamp(),
						getCurrentTime()) <= Integer.parseInt(duration)).collect(Collectors.toList());
			}

			for (TaskHistory taskHistory : taskHistories) {
				r = new JSONObject();
				r.put("type", "task");
				r.put("createdBy", taskHistory.getCreatedUserEmail());
				r.put("message", taskHistory.getMessage());
				r.put("lastUpdatedBy", taskHistory.getLastModifiedBy());
				r.put("lastModifiedTimestamp", taskHistory.getLastModifiedTimestamp());
				response.add(r);
			}

			List<Process> pendingApprovals = new ArrayList<>();
			List<Process> recentApprovals = new ArrayList<>();
			Process p = null;

			Query q = entityManager.createNativeQuery(query);
			List<Object[]> list = q.getResultList();
			for (Object[] obj : list) {
				if (((String) obj[1]).equals("PENDING")) {
					p = new Process();
					p.setProcessName((String) obj[0]);
					p.setCreatedBy((String) obj[2]);
					p.setReviewComments((String) obj[3]);
					p.setLastModifiedTimestamp((Timestamp) obj[4]);
					pendingApprovals.add(p);
				} else if (((String) obj[1]).equals("APPROVED")) {
					p = new Process();
					p.setProcessName((String) obj[0]);
					p.setCreatedBy((String) obj[2]);
					p.setReviewComments((String) obj[3]);
					p.setLastModifiedTimestamp((Timestamp) obj[4]);
					recentApprovals.add(p);
				}
			}
			if (!duration.equalsIgnoreCase("all")) {
				Predicate<Process> timestampFilter = process -> ChronoUnit.DAYS.between(
						process.getLastModifiedTimestamp().toLocalDateTime(),
						getCurrentTime()) <= Integer.parseInt(duration);

				pendingApprovals = pendingApprovals.stream().filter(timestampFilter).collect(Collectors.toList());

				recentApprovals = recentApprovals.stream().filter(timestampFilter).collect(Collectors.toList());
			}

			for (Process process : pendingApprovals) {
				r = new JSONObject();
				r.put("type", "process-pending approval");
				r.put("createdBy", process.getCreatedBy());
				r.put("processName", process.getProcessName());
				r.put("reviewComments", process.getReviewComments());
				r.put("lastModifiedTimestamp", process.getLastModifiedTimestamp());
				response.add(r);
			}

			for (Process process : recentApprovals) {
				r = new JSONObject();
				r.put("type", "process-recently approved");
				r.put("createdBy", process.getCreatedBy());
				r.put("processName", process.getProcessName());
				r.put("reviewComments", process.getReviewComments());
				r.put("lastModifiedTimestamp", process.getLastModifiedTimestamp());
				response.add(r);
			}

			return new ResponseEntity<>(response, HttpStatus.OK);
		}
	}

	private HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=" + Utils.getTenantId()+"&ApplicationName=PCS";
		ds.setJdbcUrl(url);
		ds.setSchema("public");
		ds.setDriverClassName("org.postgresql.Driver");
		ds.setIdleTimeout(6000);
		ds.setMaxLifetime(60000);
		ds.setMinimumIdle(0);
		ds.setMaximumPoolSize(1);
		ds.setConnectionTimeout(30000);
		return ds;
	}

	
	@Override
	public Map<String, Object> createDashboard(DashboardList dashboardList,String timezone) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		List<DashboardList> dashboardListByUser = dashboardListRepo.findByUserEmail(userEmail);
		try {
			List<DashboardList> dashboard = dashboardListRepo.findbyDashboardName(dashboardList.getDashboardName(),userEmail );
			if (!dashboard.isEmpty()) {
				response.put("code", ProgramErrorCodes.DASHBOARD_EXISTED.getErrorCode());
				response.put("message", ProgramErrorCodes.DASHBOARD_EXISTED.getErrorMsg());
				return response;
			}
			else if(dashboardListByUser.isEmpty()) {
				dashboardList.setDefaultDashboard(true);
			}
			else {
				dashboardList.setDefaultDashboard(false);
			}
			dashboardList.setCreatedBy(userEmail);
			dashboardList.setCreatedTimestamp(getCurrentTime());
			dashboardList.setLastModifiedTimestamp(getCurrentTime());
			DashboardList dashboardId = dashboardListRepo.save(dashboardList);
			
			dashboardList.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(dashboardList.getCreatedTimestamp(), timezone));
			dashboardList.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(dashboardList.getLastModifiedTimestamp(), timezone));
			
			response.put("data", dashboardId);
			response.put(Constants.MESSAGE, Constants.DASHBOARD_CREATED);
			response.put("code",ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			log.error("There is an error while creating dashboard " + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;

		}
		return response;
	}
	
	@Override
	public Map<String, Object> updateDashboard(DashboardList dashboardList, String timezone) throws Exception {
		Map<String, Object> map = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		Optional<DashboardList> dashboardListData = dashboardListRepo.findById(dashboardList.getId());
		Optional<DashboardList> dashboardListById = dashboardListRepo.findById(dashboardList.getId());
		if (dashboardListData.isPresent()) {
			if (dashboardList.isDefaultDashboard()) {
				DashboardList newDashboard = dashboardListData.get();
				if (dashboardList.getDashboardName() != null && !dashboardListById.get().getDashboardName().equals(dashboardList.getDashboardName())) {
					List<DashboardList> DashboardListByName = dashboardListRepo.fetchByDashboardList(dashboardList.getDashboardName(), userEmail);
					if (!DashboardListByName.isEmpty()) {
						map.put("code", ProgramErrorCodes.DASHBOARD_EXISTED.getErrorCode());
						map.put("message", ProgramErrorCodes.DASHBOARD_EXISTED.getErrorMsg());
						return map;
					}
				}
				dashboardListRepo.updateDefaultDashboard(userEmail);
				newDashboard.setDashboardName(dashboardList.getDashboardName());
				newDashboard.setCreatedBy(userEmail);
				newDashboard.setFirstName(dashboardList.getFirstName());
				newDashboard.setLastName(dashboardList.getLastName());
				newDashboard.setLastModifiedTimestamp(getCurrentTime());
				newDashboard.setDefaultDashboard(dashboardList.isDefaultDashboard());
				dashboardListRepo.save(newDashboard);
				newDashboard.setCreatedTimestamp(
						TimezoneConverter.getLocalDateTime(newDashboard.getCreatedTimestamp(), timezone));
				newDashboard.setLastModifiedTimestamp(
						TimezoneConverter.getLocalDateTime(newDashboard.getLastModifiedTimestamp(), timezone));
				map.put("data", newDashboard);
				map.put("code",ResponseCode.SUCCESS.getCode());
				map.put("message", "Dashboard Updated Successfully");
			} else {
				DashboardList newDashboard = dashboardListData.get();
				if (dashboardList.getDashboardName() != null && !dashboardListById.get().getDashboardName().equals(dashboardList.getDashboardName())) {
					List<DashboardList> DashboardListByName = dashboardListRepo.fetchByDashboardList(dashboardList.getDashboardName(), userEmail);
					if (!DashboardListByName.isEmpty()) {
						map.put("code", ProgramErrorCodes.DASHBOARD_EXISTED.getErrorCode());
						map.put("message", ProgramErrorCodes.DASHBOARD_EXISTED.getErrorMsg());
						return map;
					}
				}
				newDashboard.setDashboardName(dashboardList.getDashboardName());
				newDashboard.setCreatedBy(userEmail);
				newDashboard.setFirstName(dashboardList.getFirstName());
				newDashboard.setLastName(dashboardList.getLastName());
				newDashboard.setLastModifiedTimestamp(getCurrentTime());
				newDashboard.setDefaultDashboard(dashboardList.isDefaultDashboard());
				dashboardListRepo.save(newDashboard);
				newDashboard.setCreatedTimestamp(
						TimezoneConverter.getLocalDateTime(newDashboard.getCreatedTimestamp(), timezone));
				newDashboard.setLastModifiedTimestamp(
						TimezoneConverter.getLocalDateTime(newDashboard.getLastModifiedTimestamp(), timezone));
				map.put("data", newDashboard);
				map.put("code",ResponseCode.SUCCESS.getCode());
				map.put("message", "Dashboard Updated Successfully");
			}
		}
		return map;
	}
	
	@Override
	public Map<String, Object> fetchDashboardListByUser(String timezone) throws Exception {
		String userEmail = Utils.getUserIdFromContext();
		Map<String, Object> response = new HashMap<>();
		List<DashboardList> dashboardList = dashboardListRepo.findDashboardListByUser(userEmail);
		try {
			for (DashboardList eachDashboard : dashboardList) {
				eachDashboard.setCreatedTimestamp(
						TimezoneConverter.getLocalDateTime(eachDashboard.getCreatedTimestamp(), timezone));
				eachDashboard.setLastModifiedTimestamp(
						TimezoneConverter.getLocalDateTime(eachDashboard.getLastModifiedTimestamp(), timezone));
			}
			response.put("data", dashboardList);
			response.put(Constants.MESSAGE, "DashboardList Fetched Successfully");
			response.put("code",ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			log.error("There is an error while fetching the dashboard list" + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}

		return response;
	}
	
	
	@Override
	public Map<String, Object> deleteDashboardById(Long id) {
		Map<String, Object> response = new HashMap<>();
		Optional<DashboardList> dashboardList = dashboardListRepo.findById(id);
		if (dashboardList.isPresent()) {
			dashboardListRepo.deleteDashboardById(id);
			dashboardMetricsWidgetsRepo.deleteDashboardBySceenId(id);
			response.put(Constants.MESSAGE, "Dashboard Deleted Successfully");
		} else {
			response.put(Constants.MESSAGE, "Dashboard not found");
		}
		return response;
	}
	
	
	
	@Override
	public Map<String, Object> fetchDashboardMetricsList() throws Exception {

		Map<String, Object> response = new HashMap<>();
		List<Object> dashboardMetricsValueList = new ArrayList<>();
		try {
			List<DashboardMetrics> dashboardMetricsList = dashboardMetricsRepo.findDashboardMetricsList();
			for (DashboardMetrics eachDashboardMetrics : dashboardMetricsList) {
				if (eachDashboardMetrics.getId() == 1) {
					HashMap<String, Object> map = new HashMap<>();
					JdbcTemplate jdbcTemplate = new JdbcTemplate();
					jdbcTemplate.setDataSource(getDatasoureConfig());
					String query = "select count(*) from public.users where tenant_id = " + "'" + Utils.getTenantId()
							+ "'";
					int metricResourcesCount = jdbcTemplate.queryForObject(query, Integer.class);
					map.put("id", eachDashboardMetrics.getId());
					map.put("name", eachDashboardMetrics.getName());
					map.put("description", eachDashboardMetrics.getDescription());
					map.put("metricIcon", eachDashboardMetrics.getMetricIcon());
					map.put("metricValue", metricResourcesCount);
					dashboardMetricsValueList.add(map);
				} else if (eachDashboardMetrics.getId() == 2) {
					HashMap<String, Object> map = new HashMap<>();
					List<Integer> num = bpmnProcessInfoRepo.fetchCountOfProcess();
					Integer metricProcessCount = num.size();
					map.put("id", eachDashboardMetrics.getId());
					map.put("name", eachDashboardMetrics.getName());
					map.put("description", eachDashboardMetrics.getDescription());
					map.put("metricIcon", eachDashboardMetrics.getMetricIcon());
					map.put("metricValue", metricProcessCount);
					dashboardMetricsValueList.add(map);
				} else if (eachDashboardMetrics.getId() == 3) {
					HashMap<String, Object> map = new HashMap<>();
					List<Integer> data = bpmnProcessInfoRepo.fetchData();
					String query = "select process_id from so_config_human_tasks where task_type = 'Automated' and bot_id != 'null' group by process_id";
					Query q = entityManager.createNativeQuery(query);
					List<Integer> num = q.getResultList();
					List<Integer> commonValues = new ArrayList<>(data);
					commonValues.retainAll(num);
			        int metricProcessAutomated = commonValues.size();			
					map.put("id", eachDashboardMetrics.getId());
					map.put("name", eachDashboardMetrics.getName());
					map.put("description", eachDashboardMetrics.getDescription());
					map.put("metricIcon", eachDashboardMetrics.getMetricIcon());
					map.put("metricValue", metricProcessAutomated);
					dashboardMetricsValueList.add(map);
				} else if (eachDashboardMetrics.getId() == 4) {
					HashMap<String, Object> map = new HashMap<>();
					Integer metricProcessPendingCount = bpmnProcessInfoRepo.fetchCountOfProcessPending();
					map.put("id", eachDashboardMetrics.getId());
					map.put("name", eachDashboardMetrics.getName());
					map.put("description", eachDashboardMetrics.getDescription());
					map.put("metricIcon", eachDashboardMetrics.getMetricIcon());
					map.put("metricValue", metricProcessPendingCount);
					dashboardMetricsValueList.add(map);
				}
				List<Object> sortedDashboardMetricsValueList = dashboardMetricsValueList.stream()
				        .sorted(Comparator.comparingLong(o -> ((Map<String, Long>) o).get("id")))
				        .collect(Collectors.toList());
				response.put("data", sortedDashboardMetricsValueList);
				response.put("message", "Dashboard Metrics list fetched successfully");
				response.put("code", ResponseCode.SUCCESS.getCode());
			}
		} catch (Exception e) {
			log.error("There is an error while fetching the dashboard metrics list" + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		return response;
	}

	@Override
	public Map<String, Object> fetchDashboardWidgetsList() throws Exception {
		
		Map<String, Object> response = new HashMap<>();
		List<Object> dashboardWidgetsValueList = new ArrayList<>();
		List<Long> departmentIdsList = Utils.getDepartments();
		List<String> listOfdepatmentNames = categoryRepo.fetchDepartmentNamesBydepatmentId(departmentIdsList);
		try {
			List<DashboardWidgets> dashboardWidgetsList = dashboardWidgetsRepo.findDashboardWidgetsList();
			for(DashboardWidgets eachDashboardWidgets : dashboardWidgetsList) {
				if (eachDashboardWidgets.getId() == 1) {
					HashMap<String, Object> eachWidgetData = new HashMap<>();
					HashMap<String, Object> sampleData = new HashMap<>();
					
					eachWidgetData.put("id", eachDashboardWidgets.getId());
					eachWidgetData.put("name", eachDashboardWidgets.getName());
					eachWidgetData.put("description", eachDashboardWidgets.getDescription());
					eachWidgetData.put("widget_type", eachDashboardWidgets.getWidgetType());
					String widgetDepartment = null;
					if(eachDashboardWidgets.getDepartment() == null || eachDashboardWidgets.getDepartment().toLowerCase().equals("all")) {
						eachWidgetData.put("department","All");
						widgetDepartment = "All";
					}
					else {
						Long departmentId = Long.parseLong(eachDashboardWidgets.getDepartment());
						String departmentName = categoryRepo.fetchDepartmentName(departmentId);
						eachWidgetData.put("department",departmentName);
						widgetDepartment = departmentName;
					}
					List<Map<String, Object>> botStatusCounts = null;
				    if(widgetDepartment.equals("All")) {
				    	List<Long> listOfDepartmentIds = Utils.getDepartments();
				    	botStatusCounts = bpmnProcessInfoRepo.fetchStatusAndCountBots(listOfDepartmentIds);
				    }
				    else {
				    	String departmentId = eachDashboardWidgets.getDepartment();
				    	List<Long> listOfDepartmentIds = new ArrayList<>();
				    	listOfDepartmentIds.add(Long.parseLong(departmentId));
				    	botStatusCounts = bpmnProcessInfoRepo.fetchStatusAndCountBots(listOfDepartmentIds);
				    }
					
					ArrayList<String> labels = new ArrayList<>();
					ArrayList<HashMap<String, Object>> datasets = new ArrayList<>();
					HashMap<String, Object> dataset = new HashMap<>();
					ArrayList<BigInteger> data = new ArrayList<>();
					
					for (Map<String, Object> eachBotStatusCount : botStatusCounts) {
				    	String botStatus = (String) eachBotStatusCount.get("bot_status");
				        BigInteger botCount = (BigInteger) eachBotStatusCount.get("bot_count");
				    	labels.add(botStatus);
				    	data.add(botCount);    	
					}
					boolean allZeros = data.stream().allMatch(BigInteger.ZERO::equals);
					if(allZeros) {
						eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_NOT_FOUND);
					}
					else {
						eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_FOUND);
					}
					sampleData.put("labels", labels);
					dataset.put("data", data);
					datasets.add(dataset);
					sampleData.put("datasets", datasets);
					JSONObject sampleDataJson = new JSONObject(sampleData);
					
					eachWidgetData.put("widgetData", sampleDataJson);
			        
			        Map<String, Object> chartType = new HashMap<>();
			        chartType.put("filter", "widget");
			        chartType.put("name", "widget_type");
			        chartType.put("fieldType", "dropdown");
			        List<String> chartTypesList = new ArrayList<>();
			        chartTypesList.add("bar");
			        chartTypesList.add("pie");
			        chartTypesList.add("doughnut");
			        chartType.put("types", chartTypesList);
			        chartType.put("label", "Chart Type");

			        Map<String, Object> department = new HashMap<>();
			        department.put("filter", "department");
			        department.put("name", "department");
			        department.put("fieldType", "dropdown");	
			        List<String> departmentList = new ArrayList<>();
			        departmentList.add("All");
			        for(String eachDepartment:listOfdepatmentNames) {
			        	departmentList.add(eachDepartment);
			        }  
			        department.put("types", departmentList);
			        department.put("label", "Department");

			        List<Map<String, Object>> filterOptions = new ArrayList<>();
			        filterOptions.add(chartType);
			        filterOptions.add(department); 
			        eachWidgetData.put("filterOptions", filterOptions);
			        dashboardWidgetsValueList.add(eachWidgetData);
				}
				if(eachDashboardWidgets.getId() == 2) {
					HashMap<String, Object> eachWidgetData = new HashMap<>();
					HashMap<String, Object> sampleData = new HashMap<>();
					
					List<Long> departments = Utils.getDepartments();
					
					
					eachWidgetData.put("id", eachDashboardWidgets.getId());			
					eachWidgetData.put("name",eachDashboardWidgets.getName());
					eachWidgetData.put("description", eachDashboardWidgets.getDescription());
					eachWidgetData.put("widget_type",eachDashboardWidgets.getWidgetType());

					String widgetDepartment = null;
					if(eachDashboardWidgets.getDepartment() == null || eachDashboardWidgets.getDepartment().toLowerCase().equals("all")) {
						eachWidgetData.put("department","All");
						widgetDepartment = "All";
					}
					else {
						Long departmentId = Long.parseLong(eachDashboardWidgets.getDepartment());
						String departmentName = categoryRepo.fetchDepartmentName(departmentId);
						eachWidgetData.put("department",departmentName);
						widgetDepartment = departmentName;
					}
					
					List<Object> logsList = null;
					if(widgetDepartment.equals("All")) {
						List<Long> listOfDepartmentIds = Utils.getDepartments();
						String tenantId = Utils.getTenantId();
						String query = "SELECT bot_id, DATE_PART('minute', end_timestamp - start_timestamp)*60+ DATE_PART('second', end_timestamp - start_timestamp) as timeDuration FROM rpa_logs_level_1 WHERE bot_id IN (SELECT bot_id FROM public.rpa_meta_bot_master WHERE bot_delete_status=false and department IN(?1) and tenant_id ='"
								+ tenantId + "')";
						Query q = entityManager.createNativeQuery(query);
						q.setParameter(1, listOfDepartmentIds);
						logsList = q.getResultList();
					}
					else {
						String departmentId = eachDashboardWidgets.getDepartment();
				    	List<Long> listOfDepartmentIds = new ArrayList<>();
				    	listOfDepartmentIds.add(Long.parseLong(departmentId));
						String tenantId = Utils.getTenantId();
						String query = "SELECT bot_id, DATE_PART('minute', end_timestamp - start_timestamp)*60+ DATE_PART('second', end_timestamp - start_timestamp) as timeDuration FROM rpa_logs_level_1 WHERE bot_id IN (SELECT bot_id FROM public.rpa_meta_bot_master WHERE bot_delete_status=false and department IN(?1) and tenant_id ='"
								+ tenantId + "')";
						Query q = entityManager.createNativeQuery(query);
						q.setParameter(1, listOfDepartmentIds);
						logsList = q.getResultList();
					}
					
					ObjectMapper mapper = new ObjectMapper();
					JsonNode result = mapper.valueToTree(logsList);
					
					Map<Integer, List<Double>> groupedValues = new HashMap<>();
					List<Object> list = new ArrayList<Object>();
					
					for (JsonNode jsonNode : result) {				
						    int key = jsonNode.get(0).asInt();
						    Double value = jsonNode.get(1).isNull() ? null : jsonNode.get(1).asDouble();
						    if (value != null) {
						        if (!groupedValues.containsKey(key)) {
						            groupedValues.put(key, new ArrayList<>());
						        }  
						        groupedValues.get(key).add(value);
						    }
					}
					for (Map.Entry<Integer, List<Double>> entry : groupedValues.entrySet()) {
					    int botId = entry.getKey();
					    List<Double> timeDuration = entry.getValue();
					    double sum = 0.0;
					    int length = timeDuration.size();
					    for (double number : timeDuration) {
					        sum += number;
					    }   
					    double average = sum / length;
					    
					    JSONObject jsonObject = new JSONObject();
					    jsonObject.put("botId", botId);
					    jsonObject.put("average", average);
					    jsonObject.put("botName", dashboardMetricsWidgetsRepo.findBotNameByBotId(botId));
					   
					    list.add(jsonObject);
					}	
					Comparator<Object> comparator = new Comparator<Object>() {
					    @Override
					    public int compare(Object o1, Object o2) {
					        double avg1 = ((Map<String, Double>) o1).get("average");
					        double avg2 = ((Map<String, Double>) o2).get("average");
					        return Double.compare(avg2, avg1);
					    }
					};		
					list.sort(comparator);
					List<Object> resultList = list.subList(0, Math.min(list.size(), 5));
					
					ArrayList<String> labels = new ArrayList<>();
					ArrayList<HashMap<String, Object>> datasets = new ArrayList<>();
					HashMap<String, Object> dataset = new HashMap<>();
					ArrayList<Double> data = new ArrayList<>();
					for (int i = 0; i < resultList.size(); i++) {
						String botName = (String) ((JSONObject) resultList.get(i)).get("botName"); 
						double value = (double) ((JSONObject) resultList.get(i)).get("average");	
						labels.add((String) ((JSONObject) resultList.get(i)).get("botName"));
						data.add((double) ((JSONObject) resultList.get(i)).get("average"));
					}
					if(data.isEmpty()) {
						eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_NOT_FOUND);
					}
					else {
						eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_FOUND);
					}
					sampleData.put("labels", labels);
					dataset.put("data", data);
					datasets.add(dataset);
					
					sampleData.put("datasets", datasets);
					JSONObject sampleDataJson = new JSONObject(sampleData);
					eachWidgetData.put("widgetData", sampleDataJson);
			          
			        Map<String, Object> chartType = new HashMap<>();
			        chartType.put("filter", "widget");
			        chartType.put("name", "widget_type");
			        chartType.put("fieldType", "dropdown");
			        List<String> chartTypesList = new ArrayList<>();
			        chartTypesList.add("bar");
			        chartTypesList.add("pie");
			        chartTypesList.add("doughnut");
			        chartType.put("types", chartTypesList);
			        chartType.put("label", "Chart Type");

			        Map<String, Object> department = new HashMap<>();
			        department.put("filter", "department");
			        department.put("name", "department");
			        department.put("fieldType", "dropdown");
			        List<String> departmentList = new ArrayList<>();
			        departmentList.add("All");
			        for(String eachDepartment:listOfdepatmentNames) {
			        	departmentList.add(eachDepartment);
			        }  
			        department.put("types", departmentList);
			        department.put("label", "Department");

			        List<Map<String, Object>> filterOptions = new ArrayList<>();
			        filterOptions.add(chartType);
			        filterOptions.add(department);
			        eachWidgetData.put("filterOptions", filterOptions);
			        
			        dashboardWidgetsValueList.add(eachWidgetData);
				}
				if (eachDashboardWidgets.getId() == 3) {
					HashMap<String, Object> map = new HashMap<>();	
					
				    map.put("id", eachDashboardWidgets.getId());		
					map.put("name",eachDashboardWidgets.getName());
					map.put("description", eachDashboardWidgets.getDescription());
					map.put("widget_type",eachDashboardWidgets.getWidgetType());
					
					List<Category> departmentDataList = categoryRepo.fetchIdAndNameOfCategory();
					List<Object> listOfResourcesCountBasedOnDepartment = new ArrayList<Object>();
					for (Category eachCategory : departmentDataList) {
						String categoryName = eachCategory.getCategoryName();
						Long categoryId = eachCategory.getCategoryId();
						Integer resourcesCount =userCategoryRepo.findCountOfResourcesBasedOnDepart(categoryId);
						HashMap<String, Object> responsedata = new HashMap<>();
						responsedata.put("categoryId", categoryId);
						responsedata.put("name", categoryName);
						responsedata.put("value", resourcesCount);
						listOfResourcesCountBasedOnDepartment.add(responsedata);
					}
					
					List<Object> listOfResourcesCount = listOfResourcesCountBasedOnDepartment.stream().sorted(Comparator.comparingInt(o -> -((Map<String, Integer>) o).get("value"))).collect(Collectors.toList());
					
			        map.put("widgetData", listOfResourcesCount);
			        dashboardWidgetsValueList.add(map);

				}
				if(eachDashboardWidgets.getId() == 4) {
					HashMap<String, Object> map = new HashMap<>();
					map.put("id", eachDashboardWidgets.getId());		
					map.put("name",eachDashboardWidgets.getName());
					map.put("description", eachDashboardWidgets.getDescription());
					map.put("widget_type",eachDashboardWidgets.getWidgetType());

					List<Integer> listOfProcessId = dashboardMetricsWidgetsRepo.fetchListofRunningProcessOf();
					List<Object> listOfNextRunProcess = new ArrayList<Object>();
					
					for(Integer eachInt :listOfProcessId) {
						Integer processId = dashboardMetricsWidgetsRepo.fetchProcessId(eachInt);
						String processName = dashboardMetricsWidgetsRepo.fetchProcessName(eachInt);
						String extractedIdFromProcessName = processName.substring(0, processName.indexOf("__", processName.indexOf("__") + 1));
						String nextRunTime = dashboardMetricsWidgetsRepo.fetchNextRunTime(eachInt);
						HashMap<String, Object> responsedata = new HashMap<>();
						responsedata.put("processId", processId);
						responsedata.put("value", nextRunTime);
						responsedata.put("name", extractedIdFromProcessName);
						listOfNextRunProcess.add(responsedata);		
					}
					map.put("widgetData", listOfNextRunProcess);
					dashboardWidgetsValueList.add(map);
				}
//				if(eachDashboardWidgets.getId() == 5) {
//					HashMap<String, Object> map = new HashMap<>();
//					map.put("id", eachDashboardWidgets.getId());		
//					map.put("name",eachDashboardWidgets.getName());
//					map.put("description", eachDashboardWidgets.getDescription());
//					map.put("widget_type",eachDashboardWidgets.getWidgetType());
//
//					List<Projects> listOfProjects = projectsRepository.fectchAllProjects();
//					List<Object> listOfResourcesCountBasedOnProjects = new ArrayList<Object>();
//					
//					for(Projects eachProject :listOfProjects) {						
//						String projectName = eachProject.getProjectName();
//						Long id = eachProject.getId();
//						Integer resourcesCount = resourcesRepository.getResourcesCount(id);
//						HashMap<String, Object> responsedata = new HashMap<>();
//						responsedata.put("projectId", id);
//						responsedata.put("name", projectName);
//						responsedata.put("value", resourcesCount);
//						listOfResourcesCountBasedOnProjects.add(responsedata);		
//					}	
//					List<Object> sortedList = listOfResourcesCountBasedOnProjects.stream()
//					        .sorted(Comparator.comparingInt(o -> -((Map<String, Integer>) o).get("value")))
//					        .collect(Collectors.toList());
//				
//					map.put("widgetData", sortedList);
//					dashboardWidgetsValueList.add(map);
//				}
			}
			List<Object> sortedDashboardWidgetsValueList = dashboardWidgetsValueList.stream()
			        .sorted(Comparator.comparingLong(o -> ((Map<String, Long>) o).get("id")))
			        .collect(Collectors.toList());
			response.put("widgetData", sortedDashboardWidgetsValueList);
			response.put("message", "Dashboard Widgets list fetched successfully");
			response.put("code",ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			log.error("There is an error while fetching the dashboard widgets list" + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		return response;
	}
	
	
	@Override
	public Map<String, Object> saveDashboardMetricsWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets, String timezone) {
		Map<String, Object> response = new HashMap<>();
		try {
			for(DashboardMetricsWidgets eachDashboardMetricsWidgets : dashboardMetricsWidgets) {
				eachDashboardMetricsWidgets.setCreatedTimestamp(getCurrentTime());
				eachDashboardMetricsWidgets.setLastModifiedTimestamp(getCurrentTime());
				if((eachDashboardMetricsWidgets.getDepartment().toLowerCase()).equals("all")) {
					eachDashboardMetricsWidgets.setDepartment("All");
				}
				else {
					String departmentId = categoryRepo.fetchDepartmentId(eachDashboardMetricsWidgets.getDepartment());
					eachDashboardMetricsWidgets.setDepartment(departmentId);
				}
				DashboardMetricsWidgets dashboardMetricsWidgetsData = dashboardMetricsWidgetsRepo.save(eachDashboardMetricsWidgets);
				
				eachDashboardMetricsWidgets.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(eachDashboardMetricsWidgets.getCreatedTimestamp(), timezone));
				eachDashboardMetricsWidgets.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(eachDashboardMetricsWidgets.getLastModifiedTimestamp(), timezone));
			}
			response.put(Constants.MESSAGE, "Dashboard Metrics or Widgets Saved Successfully");
			response.put("code",ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			log.error("There is an error while saving dashboard metrics and widgets " + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;

		}
		return response;
	}

	@Override
	public Map<String, Object> fetchDashboardMetricsAndWidgetsValues(Long screenId) {
		Map<String, Object> response = new HashMap<>();
		List<DashboardMetricsWidgets> listOfMetrics = new ArrayList<>();
		List<DashboardMetricsWidgets> listOfWidgets = new ArrayList<>();
		List<Object> metricsValueList = new ArrayList<>();
		List<Object> widgetsValueList = new ArrayList<>();
		List<DashboardMetricsWidgets> dashboardMetricsWidgets = dashboardMetricsWidgetsRepo.fetchMetricsAndWidgetsList(screenId);
		
		for (DashboardMetricsWidgets eachDashboardMetricsWidgets : dashboardMetricsWidgets) {
			if (eachDashboardMetricsWidgets.getType().equals("metric")) {
				listOfMetrics.add(eachDashboardMetricsWidgets);
			} else {
				listOfWidgets.add(eachDashboardMetricsWidgets);
			}
		}
		
		for (DashboardMetricsWidgets eachMetric:listOfMetrics) {
			if(eachMetric.getChildId() == 1) {	
				HashMap<String, Object> map = new HashMap<>();	
				JdbcTemplate jdbcTemplate = new JdbcTemplate();
				jdbcTemplate.setDataSource(getDatasoureConfig());
				String query = "select count(*) from public.users where tenant_id = " + "'" + Utils.getTenantId() + "'";
				int metricResourcesCount = jdbcTemplate.queryForObject(query, Integer.class);
				DashboardMetrics dashboardMetricsDataById = dashboardMetricsRepo.fetchDataById(eachMetric.getChildId());
				map.put("id", eachMetric.getId());
				map.put("childId",eachMetric.getChildId());		
				map.put("name",eachMetric.getName());
				map.put("metricIcon", dashboardMetricsDataById.getMetricIcon());
				map.put("metricValue", metricResourcesCount);
				metricsValueList.add(map);			
			}
			else if(eachMetric.getChildId() == 2) {
				HashMap<String, Object> map = new HashMap<>();	
			    List<Integer> num = bpmnProcessInfoRepo.fetchCountOfProcess();
			    Integer metricProcessCount = num.size();
			    DashboardMetrics dashboardMetricsDataById = dashboardMetricsRepo.fetchDataById(eachMetric.getChildId());
			    map.put("id", eachMetric.getId());
				map.put("childId",eachMetric.getChildId());			
				map.put("name",eachMetric.getName());
				map.put("metricIcon", dashboardMetricsDataById.getMetricIcon());
				map.put("metricValue", metricProcessCount);
				metricsValueList.add(map);
			}
			else if(eachMetric.getChildId() == 3) {
				HashMap<String, Object> map = new HashMap<>();		
				List<Integer> data = bpmnProcessInfoRepo.fetchData();
				String query = "select process_id from so_config_human_tasks where task_type = 'Automated' and bot_id != 'null' group by process_id";
				Query q = entityManager.createNativeQuery(query);
				List<Integer> num = q.getResultList();
				List<Integer> commonValues = new ArrayList<>(data);
				commonValues.retainAll(num);
		        int metricProcessAutomated = commonValues.size();
		        DashboardMetrics dashboardMetricsDataById = dashboardMetricsRepo.fetchDataById(eachMetric.getChildId());
			    map.put("id", eachMetric.getId());
				map.put("childId",eachMetric.getChildId());			
				map.put("name",eachMetric.getName());
				map.put("metricIcon", dashboardMetricsDataById.getMetricIcon());
				map.put("metricValue", metricProcessAutomated);
				metricsValueList.add(map);
			}
			else if(eachMetric.getChildId() == 4) {
				HashMap<String, Object> map = new HashMap<>();
			    Integer metricProcessPendingCount = bpmnProcessInfoRepo.fetchCountOfProcessPending();
			    DashboardMetrics dashboardMetricsDataById = dashboardMetricsRepo.fetchDataById(eachMetric.getChildId());
			    map.put("id", eachMetric.getId());
				map.put("childId",eachMetric.getChildId());			
				map.put("name",eachMetric.getName());
				map.put("metricIcon", dashboardMetricsDataById.getMetricIcon());
				map.put("metricValue", metricProcessPendingCount);
				metricsValueList.add(map);
			}
		}
        metricsValueList.sort(Comparator.comparingLong(metric -> (long) ((Map<String, Object>) metric).get("id")));
		response.put("metrics", metricsValueList);
		
		for(DashboardMetricsWidgets eachwidget:listOfWidgets) {	
			List<Long> departmentIdsList = Utils.getDepartments();
			List<String> listOfdepatmentNames = categoryRepo.fetchDepartmentNamesBydepatmentId(departmentIdsList);
	
			if(eachwidget.getChildId() == 1) {
				HashMap<String, Object> sampleData = new HashMap<>();
				HashMap<String, Object> eachWidgetData = new HashMap<>();
				
				eachWidgetData.put("id", eachwidget.getId());
				eachWidgetData.put("childId",eachwidget.getChildId());			
				eachWidgetData.put("name",eachwidget.getName());
				eachWidgetData.put("widget_type",eachwidget.getWidgetType());
				String widgetDepartment = null;
				if(eachwidget.getDepartment() == null || eachwidget.getDepartment().toLowerCase().equals("all")) {
					eachWidgetData.put("department","All");
					widgetDepartment = "All";
				}
				else {
					Long departmentId = Long.parseLong(eachwidget.getDepartment());
					String departmentName = categoryRepo.fetchDepartmentName(departmentId);
					eachWidgetData.put("department",departmentName);
					widgetDepartment = departmentName;
				}
				List<Map<String, Object>> botStatusCounts = null;
				if(widgetDepartment.equals("All")) {
					List<Long> listOfDepartmentIds = Utils.getDepartments();
					botStatusCounts = bpmnProcessInfoRepo.fetchStatusAndCountBots(listOfDepartmentIds);
				}
				else {
					String departmentId = eachwidget.getDepartment();
			    	List<Long> listOfDepartmentIds = new ArrayList<>();
			    	listOfDepartmentIds.add(Long.parseLong(departmentId));
					botStatusCounts = bpmnProcessInfoRepo.fetchStatusAndCountBots(listOfDepartmentIds);
				}
				ArrayList<String> labels = new ArrayList<>();
				ArrayList<HashMap<String, Object>> datasets = new ArrayList<>();
				HashMap<String, Object> dataset = new HashMap<>();
				ArrayList<BigInteger> data = new ArrayList<>();
				
				for (Map<String, Object> eachBotStatusCount : botStatusCounts) {
			    	String botStatus = (String) eachBotStatusCount.get("bot_status");
			        BigInteger botCount = (BigInteger) eachBotStatusCount.get("bot_count");
			    	labels.add(botStatus);
			    	data.add(botCount);    	
				}
				boolean allZeros = data.stream().allMatch(BigInteger.ZERO::equals);
				if(allZeros) {
					eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_NOT_FOUND);
				}
				else {
					eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_FOUND);
				}
				sampleData.put("labels", labels);
				dataset.put("data", data);
				datasets.add(dataset);
				sampleData.put("datasets", datasets);
				JSONObject sampleDataJson = new JSONObject(sampleData);
				
				eachWidgetData.put("widgetData", sampleDataJson);

				
				HashMap<String, Object> chartOptions = new HashMap<>();
		        HashMap<String, Object> plugins = new HashMap<>();
		        HashMap<String, Object> legend = new HashMap<>();
		        legend.put("position", "bottom");
		        plugins.put("legend", legend);
		        chartOptions.put("plugins", plugins);
		        JSONObject chartOptionsJson = new JSONObject(chartOptions);
		        eachWidgetData.put("chartOptions", chartOptionsJson);
		        
		        Map<String, Object> chartType = new HashMap<>();
		        chartType.put("filter", "widget");
		        chartType.put("name", "widget_type");
		        chartType.put("fieldType", "dropdown");
		        List<String> chartTypesList = new ArrayList<>();
		        chartTypesList.add("Bar");
		        chartTypesList.add("Pie");
		        chartTypesList.add("Doughnut");
		        chartType.put("types", chartTypesList);
		        chartType.put("label", "Chart Type");

		        Map<String, Object> department = new HashMap<>();
		        department.put("filter", "department");
		        department.put("name", "department");
		        department.put("fieldType", "dropdown");
		        List<String> departmentList = new ArrayList<>();
		        departmentList.add("All");
		        for(String eachDepartment:listOfdepatmentNames) {
		        	departmentList.add(eachDepartment);
		        }  
		        department.put("types", departmentList);
		        department.put("label", "Department");

		        List<Map<String, Object>> filterOptions = new ArrayList<>();
		        filterOptions.add(chartType);
		        filterOptions.add(department); 
		        eachWidgetData.put("filterOptions", filterOptions);
		        widgetsValueList.add(eachWidgetData);
			}
			if(eachwidget.getChildId() == 2) {
				HashMap<String, Object> eachWidgetData = new HashMap<>();
				HashMap<String, Object> sampleData = new HashMap<>();
				
				eachWidgetData.put("id", eachwidget.getId());
				eachWidgetData.put("childId",eachwidget.getChildId());			
				eachWidgetData.put("name",eachwidget.getName());
				eachWidgetData.put("widget_type",eachwidget.getWidgetType());
				
				String widgetDepartment = null;
				if(eachwidget.getDepartment() == null || eachwidget.getDepartment().toLowerCase().equals("all")) {
					eachWidgetData.put("department","All");
					widgetDepartment = "All";
				}
				else {
					Long departmentId = Long.parseLong(eachwidget.getDepartment());
					String departmentName = categoryRepo.fetchDepartmentName(departmentId);
					eachWidgetData.put("department",departmentName);
					widgetDepartment = departmentName;
				}

				List<Object> logsList = null;
				if(widgetDepartment.equals("All")) {
					List<Long> listOfDepartmentIds = Utils.getDepartments();
					String tenantId = Utils.getTenantId();
					String query = "SELECT bot_id, DATE_PART('minute', end_timestamp - start_timestamp)*60+ DATE_PART('second', end_timestamp - start_timestamp) as timeDuration FROM rpa_logs_level_1 WHERE bot_id IN (SELECT bot_id FROM public.rpa_meta_bot_master WHERE bot_delete_status=false and department IN(?1) and tenant_id ='"
							+ tenantId + "')";
					Query q = entityManager.createNativeQuery(query);
					q.setParameter(1, listOfDepartmentIds);
					logsList = q.getResultList();
				}
				else {
					String departmentId = eachwidget.getDepartment();
			    	List<Long> listOfDepartmentIds = new ArrayList<>();
			    	listOfDepartmentIds.add(Long.parseLong(departmentId));
					String tenantId = Utils.getTenantId();
					String query = "SELECT bot_id, DATE_PART('minute', end_timestamp - start_timestamp)*60+ DATE_PART('second', end_timestamp - start_timestamp) as timeDuration FROM rpa_logs_level_1 WHERE bot_id IN (SELECT bot_id FROM public.rpa_meta_bot_master WHERE bot_delete_status=false and department IN(?1) and tenant_id ='"
							+ tenantId + "')";
					Query q = entityManager.createNativeQuery(query);
					q.setParameter(1, listOfDepartmentIds);
					logsList = q.getResultList();
				}
				
				ObjectMapper mapper = new ObjectMapper();
				JsonNode result = mapper.valueToTree(logsList);
				
				Map<Integer, List<Double>> groupedValues = new HashMap<>();
				List<Object> list = new ArrayList<Object>();
				
				for (JsonNode jsonNode : result) {				
					    int key = jsonNode.get(0).asInt();
					    Double value = jsonNode.get(1).isNull() ? null : jsonNode.get(1).asDouble();
					    if (value != null) {
					        if (!groupedValues.containsKey(key)) {
					            groupedValues.put(key, new ArrayList<>());
					        }  
					        groupedValues.get(key).add(value);
					    }
				}
				for (Map.Entry<Integer, List<Double>> entry : groupedValues.entrySet()) {
				    int botId = entry.getKey();
				    List<Double> timeDuration = entry.getValue();
				    double sum = 0.0;
				    int length = timeDuration.size();
				    for (double number : timeDuration) {
				        sum += number;
				    }   
				    double average = sum / length;
				    
				    JSONObject jsonObject = new JSONObject();
				    jsonObject.put("botId", botId);
				    jsonObject.put("average", average);
				    jsonObject.put("botName", dashboardMetricsWidgetsRepo.findBotNameByBotId(botId));
				    
				    list.add(jsonObject);
				}	
				Comparator<Object> comparator = new Comparator<Object>() {
				    @Override
				    public int compare(Object o1, Object o2) {
				        double avg1 = ((Map<String, Double>) o1).get("average");
				        double avg2 = ((Map<String, Double>) o2).get("average");
				        return Double.compare(avg2, avg1);
				    }
				};		
				list.sort(comparator);
				List<Object> resultList = list.subList(0, Math.min(list.size(), 5));
				
								
				ArrayList<String> labels = new ArrayList<>();
				ArrayList<HashMap<String, Object>> datasets = new ArrayList<>();
				HashMap<String, Object> dataset = new HashMap<>();
				ArrayList<Double> data = new ArrayList<>();
				for (int i = 0; i < resultList.size(); i++) {
					String botName = (String) ((JSONObject) resultList.get(i)).get("botName"); 
					double value = (double) ((JSONObject) resultList.get(i)).get("average");	
					labels.add((String) ((JSONObject) resultList.get(i)).get("botName"));
					data.add((double) ((JSONObject) resultList.get(i)).get("average"));
				}	
				if(data.isEmpty()) {
					eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_NOT_FOUND);
				}
				else {
					eachWidgetData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_FOUND);
				}
				sampleData.put("labels", labels);
				dataset.put("data", data);
				datasets.add(dataset);
				
				sampleData.put("datasets", datasets);
				JSONObject sampleDataJson = new JSONObject(sampleData);
				eachWidgetData.put("widgetData", sampleDataJson);
		        
		        HashMap<String, Object> chartOptions = new HashMap<>();
		        HashMap<String, Object> plugins = new HashMap<>();
		        HashMap<String, Object> legend = new HashMap<>();
		        legend.put("position", "bottom");
		        plugins.put("legend", legend);
		        chartOptions.put("plugins", plugins);
		        JSONObject chartOptionsJson = new JSONObject(chartOptions);
		        eachWidgetData.put("chartOptions", chartOptionsJson);
		        
		        Map<String, Object> chartType = new HashMap<>();
		        chartType.put("filter", "widget");
		        chartType.put("name", "widget_type");
		        chartType.put("fieldType", "dropdown");
		        List<String> chartTypesList = new ArrayList<>();
		        chartTypesList.add("Bar");
		        chartTypesList.add("Pie");
		        chartTypesList.add("Doughnut");
		        chartType.put("types", chartTypesList);
		        chartType.put("label", "Chart Type");

		        Map<String, Object> department = new HashMap<>();
		        department.put("filter", "department");
		        department.put("name", "department");
		        department.put("fieldType", "dropdown");
		        List<String> departmentList = new ArrayList<>();
		        departmentList.add("All");
		        for(String eachDepartment:listOfdepatmentNames) {
		        	departmentList.add(eachDepartment);
		        }  
		        department.put("types", departmentList);
		        department.put("label", "Department");

		        List<Map<String, Object>> filterOptions = new ArrayList<>();
		        filterOptions.add(chartType);
		        filterOptions.add(department);
		        eachWidgetData.put("filterOptions", filterOptions);
		        
		        widgetsValueList.add(eachWidgetData);
			}
			
			if(eachwidget.getChildId() == 3) {
				HashMap<String, Object> map = new HashMap<>();
				map.put("id", eachwidget.getId());
				map.put("childId",eachwidget.getChildId());			
				map.put("name",eachwidget.getName());
				map.put("widget_type",eachwidget.getWidgetType());
				
				List<Category> departmentDataList = categoryRepo.fetchIdAndNameOfCategory();
				List<Object> listOfResourcesCountBasedOnDepartment = new ArrayList<Object>();
				for (Category eachCategory : departmentDataList) {
					String categoryName = eachCategory.getCategoryName();
					Long categoryId = eachCategory.getCategoryId();
					Integer resourcesCount =userCategoryRepo.findCountOfResourcesBasedOnDepart(categoryId);
					HashMap<String, Object> responsedata = new HashMap<>();
					responsedata.put("categoryId", categoryId);
					responsedata.put("name", categoryName);
					responsedata.put("value", resourcesCount);
					listOfResourcesCountBasedOnDepartment.add(responsedata);
				}		
				List<Object> listOfResourcesCount = listOfResourcesCountBasedOnDepartment.stream().sorted(Comparator.comparingInt(o -> -((Map<String, Integer>) o).get("value"))).collect(Collectors.toList());
				
		        map.put("widgetData", listOfResourcesCount);
		        widgetsValueList.add(map);
			}
			if(eachwidget.getChildId() == 4) {
				HashMap<String, Object> map = new HashMap<>();
				map.put("id", eachwidget.getId());
				map.put("childId",eachwidget.getChildId());			
				map.put("name",eachwidget.getName());
				map.put("widget_type",eachwidget.getWidgetType());
				List<Integer> listOfProcessId = dashboardMetricsWidgetsRepo.fetchListofRunningProcessOf();
				List<Object> listOfNextRunProcess = new ArrayList<Object>();
				
				for(Integer eachInt :listOfProcessId) {
					Integer processId = dashboardMetricsWidgetsRepo.fetchProcessId(eachInt);
					String processName = dashboardMetricsWidgetsRepo.fetchProcessName(eachInt);
					String extractedIdFromProcessName = processName.substring(0, processName.indexOf("__", processName.indexOf("__") + 1));
					String nextRunTime = dashboardMetricsWidgetsRepo.fetchNextRunTime(eachInt);
					HashMap<String, Object> responsedata = new HashMap<>();
					responsedata.put("processId", processId);
					responsedata.put("value", nextRunTime);
					responsedata.put("name", extractedIdFromProcessName);
					listOfNextRunProcess.add(responsedata);		
				}
				map.put("widgetData", listOfNextRunProcess);
				widgetsValueList.add(map);

			}
//			if(eachwidget.getChildId() == 5) {
//				HashMap<String, Object> map = new HashMap<>();
//				map.put("id", eachwidget.getId());
//				map.put("childId",eachwidget.getChildId());			
//				map.put("name",eachwidget.getName());
//				map.put("widget_type",eachwidget.getWidgetType());
//
//				List<Projects> listOfProjects = projectsRepository.fectchAllProjects();
//				List<Object> listOfResourcesCountBasedOnProjects = new ArrayList<Object>();
//				
//				for(Projects eachProject :listOfProjects) {						
//					String projectName = eachProject.getProjectName();
//					Long id = eachProject.getId();
//					Integer resourcesCount = resourcesRepository.getResourcesCount(id);
//					HashMap<String, Object> responsedata = new HashMap<>();
//					responsedata.put("projectId", id);
//					responsedata.put("name", projectName);
//					responsedata.put("value", resourcesCount);
//					listOfResourcesCountBasedOnProjects.add(responsedata);		
//				}	
//				List<Object> sortedList = listOfResourcesCountBasedOnProjects.stream()
//				        .sorted(Comparator.comparingInt(o -> -((Map<String, Integer>) o).get("value")))
//				        .collect(Collectors.toList());
//			
//				map.put("widgetData", sortedList);
//				widgetsValueList.add(map);
//			}

		}
		widgetsValueList.sort(Comparator.comparingLong(widget -> (long) ((Map<String, Object>) widget).get("id")));
		response.put("widgets", widgetsValueList);
		return response;

	}

	@Override
	public Map<String, Object> deleteDashboardMetricOrWidgetById(Long id) {
		Map<String, Object> response = new HashMap<>();
		Optional<DashboardMetricsWidgets> dashboardMetricsWidgetsById = dashboardMetricsWidgetsRepo.findById(id);
		if (dashboardMetricsWidgetsById.isPresent()) {
			dashboardMetricsWidgetsRepo.deleteDashboardMetricOrWidgetById(id);
			response.put(Constants.MESSAGE, "DashboardMetricOrWidget Deleted Successfully");
		} else {
			response.put(Constants.MESSAGE, "DashboardMetricOrWidget not found");
		}
		return response;
	}

	@Override
	public Map<String, Object> updateDashboardMetricsWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets,
			Long screenId, String timezone) {
		
		dashboardMetricsWidgetsRepo.deleteDashboardMetricsAndWidgets(screenId);
		Map<String, Object> response = new HashMap<>();
		try {
			for(DashboardMetricsWidgets eachUpdateDashboardMetricsWidgets : dashboardMetricsWidgets) {
				eachUpdateDashboardMetricsWidgets.setCreatedTimestamp(getCurrentTime());
				eachUpdateDashboardMetricsWidgets.setLastModifiedTimestamp(getCurrentTime());
				if((eachUpdateDashboardMetricsWidgets.getDepartment().toLowerCase()).equals("all")) {
					eachUpdateDashboardMetricsWidgets.setDepartment("All");
				}
				else {
					String departmentId = categoryRepo.fetchDepartmentId(eachUpdateDashboardMetricsWidgets.getDepartment());
					eachUpdateDashboardMetricsWidgets.setDepartment(departmentId);
				}
				DashboardMetricsWidgets updateDashboardMetricsWidgetsData = dashboardMetricsWidgetsRepo.save(eachUpdateDashboardMetricsWidgets);
				
				eachUpdateDashboardMetricsWidgets.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(eachUpdateDashboardMetricsWidgets.getCreatedTimestamp(), timezone));
				eachUpdateDashboardMetricsWidgets.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(eachUpdateDashboardMetricsWidgets.getLastModifiedTimestamp(), timezone));
			}
			response.put(Constants.MESSAGE, "Update Dashboard Metrics or Widgets Saved Successfully");
			response.put("code",ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			log.error("There is an error while  update dashboard metrics and widgets " + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;

		}
		return response;	
	}
	
	
	
	@Override
	public Map<String, Object> updateNewDashboardMetricsWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets,
			Long screenId, String timezone) {
		Map<String, Object> response = new HashMap<>();
		List<DashboardMetricsWidgets> listOfDashboardMetricsAndWidgets = dashboardMetricsWidgetsRepo.fetchMetricsAndWidgetsListBySceenId(screenId);
		List<Long> idList = new ArrayList<>();
		for (DashboardMetricsWidgets dashboardMetricsWidget : listOfDashboardMetricsAndWidgets) {
			idList.add(dashboardMetricsWidget.getId());
		}
		try {
			for (DashboardMetricsWidgets eachUpdateDashboardMetricsWidgets : dashboardMetricsWidgets) {
				if (eachUpdateDashboardMetricsWidgets.getId() == null) {
					eachUpdateDashboardMetricsWidgets.setCreatedTimestamp(getCurrentTime());
					eachUpdateDashboardMetricsWidgets.setLastModifiedTimestamp(getCurrentTime());
					DashboardMetricsWidgets dashboardMetricsWidgetsData = dashboardMetricsWidgetsRepo
							.save(eachUpdateDashboardMetricsWidgets);
				} else {
					idList.remove(eachUpdateDashboardMetricsWidgets.getId());
				}
			}
			for(Long id:idList) {
				dashboardMetricsWidgetsRepo.deleteMetricOrWidget(id);	
			}
			response.put(Constants.MESSAGE, "Dashboard Metrics or Widgets Saved Successfully");
			response.put("code", ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			log.error("There is an error while saving dashboard metrics and widgets " + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		return response;
	}

	@Override
	public Map<String, Object> updateEachDashboardMetricsOrWidgets(List<DashboardMetricsWidgets> dashboardMetricsWidgets, String timezone) throws Exception {
		Map<String, Object> response = new HashMap<>();
		List<Object> updateDashboardList = new ArrayList<Object>();
		List<Object> widgetsValueList = new ArrayList<>();
		try {
			for(DashboardMetricsWidgets eachDashboardMetricsWidgets: dashboardMetricsWidgets) {
				Optional<DashboardMetricsWidgets> dashboardMetricWidget = dashboardMetricsWidgetsRepo.findById(eachDashboardMetricsWidgets.getId());
				if(dashboardMetricWidget.isPresent()) {
					DashboardMetricsWidgets newDashboardMetricWidget = dashboardMetricWidget.get();
					newDashboardMetricWidget.setScreenId(eachDashboardMetricsWidgets.getScreenId());
					newDashboardMetricWidget.setType(eachDashboardMetricsWidgets.getType());
					newDashboardMetricWidget.setChildId(eachDashboardMetricsWidgets.getChildId());
					newDashboardMetricWidget.setWidgetType(eachDashboardMetricsWidgets.getWidgetType());
					newDashboardMetricWidget.setName(eachDashboardMetricsWidgets.getName());
					newDashboardMetricWidget.setLastModifiedTimestamp(getCurrentTime());
					if((eachDashboardMetricsWidgets.getDepartment().toLowerCase()).equals("all")) {
						newDashboardMetricWidget.setDepartment("All");
					}
					else {
						String departmentId = categoryRepo.fetchDepartmentId(eachDashboardMetricsWidgets.getDepartment());
						newDashboardMetricWidget.setDepartment(departmentId);
					}
					dashboardMetricsWidgetsRepo.save(newDashboardMetricWidget);
					
					newDashboardMetricWidget.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(newDashboardMetricWidget.getCreatedTimestamp(), timezone));
					newDashboardMetricWidget.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(newDashboardMetricWidget.getLastModifiedTimestamp(), timezone));	
					updateDashboardList.add(newDashboardMetricWidget);
					
					List<Long> departmentIdsList = Utils.getDepartments();
					List<String> listOfdepatmentNames = categoryRepo.fetchDepartmentNamesBydepatmentId(departmentIdsList);
					
					if(eachDashboardMetricsWidgets.getChildId()== 1) {
						HashMap<String, Object> sampleData = new HashMap<>();
						HashMap<String, Object> eachDashboardData = new HashMap<>();
						
						eachDashboardData.put("id", eachDashboardMetricsWidgets.getId());
						eachDashboardData.put("childId",eachDashboardMetricsWidgets.getChildId());			
						eachDashboardData.put("name",eachDashboardMetricsWidgets.getName());
						eachDashboardData.put("widget_type",eachDashboardMetricsWidgets.getWidgetType());
						
						String widgetDepartment = null;
						if(eachDashboardMetricsWidgets.getDepartment() == null || eachDashboardMetricsWidgets.getDepartment().toLowerCase().equals("all")) {
							eachDashboardData.put("department","All");
							widgetDepartment = "All";
						}
						else {
							Long departmentId = Long.parseLong(newDashboardMetricWidget.getDepartment());
							String departmentName = categoryRepo.fetchDepartmentName(departmentId);
							eachDashboardData.put("department",departmentName);
							widgetDepartment = departmentName;
						}
					    
						List<Map<String, Object>> botStatusCounts = null;
						if(widgetDepartment.equals("All")) {
							List<Long> listOfDepartmentIds = Utils.getDepartments();
							botStatusCounts = bpmnProcessInfoRepo.fetchStatusAndCountBots(listOfDepartmentIds);
						}
						else {
							String departmentId = newDashboardMetricWidget.getDepartment();
					    	List<Long> listOfDepartmentIds = new ArrayList<>();
					    	listOfDepartmentIds.add(Long.parseLong(departmentId));
					    	botStatusCounts = bpmnProcessInfoRepo.fetchStatusAndCountBots(listOfDepartmentIds);
						}	
						ArrayList<String> labels = new ArrayList<>();
						ArrayList<HashMap<String, Object>> datasets = new ArrayList<>();
						HashMap<String, Object> dataset = new HashMap<>();
						ArrayList<BigInteger> data = new ArrayList<>();
						
						for (Map<String, Object> eachBotStatusCount : botStatusCounts) {
					    	String botStatus = (String) eachBotStatusCount.get("bot_status");
					        BigInteger botCount = (BigInteger) eachBotStatusCount.get("bot_count");
					    	labels.add(botStatus);
					    	data.add(botCount);    	
						}
						boolean allZeros = data.stream().allMatch(BigInteger.ZERO::equals);
						if(allZeros) {
							eachDashboardData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_NOT_FOUND);
						}
						else {
							eachDashboardData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_FOUND);
						}
						sampleData.put("labels", labels);
						dataset.put("data", data);
						datasets.add(dataset);
						sampleData.put("datasets", datasets);
						JSONObject sampleDataJson = new JSONObject(sampleData);	
						eachDashboardData.put("widgetData", sampleDataJson);

						
						HashMap<String, Object> chartOptions = new HashMap<>();
				        HashMap<String, Object> plugins = new HashMap<>();
				        HashMap<String, Object> legend = new HashMap<>();
				        legend.put("position", "bottom");
				        plugins.put("legend", legend);
				        chartOptions.put("plugins", plugins);
				        JSONObject chartOptionsJson = new JSONObject(chartOptions);
				        eachDashboardData.put("chartOptions", chartOptionsJson);
				        
				        Map<String, Object> chartType = new HashMap<>();
				        chartType.put("filter", "widget");
				        chartType.put("name", "widget_type");
				        chartType.put("fieldType", "dropdown");
				        List<String> chartTypesList = new ArrayList<>();
				        chartTypesList.add("Bar");
				        chartTypesList.add("Pie");
				        chartTypesList.add("Doughnut");
				        chartType.put("types", chartTypesList);
				        chartType.put("label", "Chart Type");

				        Map<String, Object> department = new HashMap<>();
				        department.put("filter", "department");
				        department.put("name", "department");
				        department.put("fieldType", "dropdown");
				        List<String> departmentList = new ArrayList<>();
				        departmentList.add("All");
				        for(String eachDepartment:listOfdepatmentNames) {
				        	departmentList.add(eachDepartment);
				        }  
				        department.put("types", departmentList);
				        department.put("label", "Department");

				        List<Map<String, Object>> filterOptions = new ArrayList<>();
				        filterOptions.add(chartType);
				        filterOptions.add(department); 
				        eachDashboardData.put("filterOptions", filterOptions);
				        
				        widgetsValueList.add(eachDashboardData);
					}
					if(eachDashboardMetricsWidgets.getChildId()== 2) {
						HashMap<String, Object> eachDashboardData = new HashMap<>();
						HashMap<String, Object> sampleData = new HashMap<>();
						
						eachDashboardData.put("id", eachDashboardMetricsWidgets.getId());
						eachDashboardData.put("childId",eachDashboardMetricsWidgets.getChildId());			
						eachDashboardData.put("name",eachDashboardMetricsWidgets.getName());
						eachDashboardData.put("widget_type",eachDashboardMetricsWidgets.getWidgetType());
						
						String widgetDepartment = null;
						if(eachDashboardMetricsWidgets.getDepartment() == null || eachDashboardMetricsWidgets.getDepartment().toLowerCase().equals("all")) {
							eachDashboardData.put("department","All");
							widgetDepartment = "All";
						}
						else {
							Long departmentId = Long.parseLong(newDashboardMetricWidget.getDepartment());
							String departmentName = categoryRepo.fetchDepartmentName(departmentId);
							eachDashboardData.put("department",departmentName);
							widgetDepartment = departmentName;
						}
						
						List<Object> logsList = null;
						if(widgetDepartment.equals("All")) {
							List<Long> listOfDepartmentIds = Utils.getDepartments();
							String tenantId = Utils.getTenantId();
							String query = "SELECT bot_id, DATE_PART('minute', end_timestamp - start_timestamp)*60+ DATE_PART('second', end_timestamp - start_timestamp) as timeDuration FROM rpa_logs_level_1 WHERE bot_id IN (SELECT bot_id FROM public.rpa_meta_bot_master WHERE bot_delete_status=false and department IN(?1) and tenant_id ='"
									+ tenantId + "')";
							Query q = entityManager.createNativeQuery(query);
							q.setParameter(1, listOfDepartmentIds);
							logsList = q.getResultList();
						}
						else {
							String departmentId = newDashboardMetricWidget.getDepartment();
					    	List<Long> listOfDepartmentIds = new ArrayList<>();
					    	listOfDepartmentIds.add(Long.parseLong(departmentId));
					    	String tenantId = Utils.getTenantId();
							String query = "SELECT bot_id, DATE_PART('minute', end_timestamp - start_timestamp)*60+ DATE_PART('second', end_timestamp - start_timestamp) as timeDuration FROM rpa_logs_level_1 WHERE bot_id IN (SELECT bot_id FROM public.rpa_meta_bot_master WHERE bot_delete_status=false and department IN(?1) and tenant_id ='"
									+ tenantId + "')";
							Query q = entityManager.createNativeQuery(query);
							q.setParameter(1, listOfDepartmentIds);
							logsList = q.getResultList();
						}
						
						ObjectMapper mapper = new ObjectMapper();
						JsonNode result = mapper.valueToTree(logsList);
						
						Map<Integer, List<Double>> groupedValues = new HashMap<>();
						List<Object> list = new ArrayList<Object>();
						
						for (JsonNode jsonNode : result) {				
							    int key = jsonNode.get(0).asInt();
							    Double value = jsonNode.get(1).isNull() ? null : jsonNode.get(1).asDouble();
							    if (value != null) {
							        if (!groupedValues.containsKey(key)) {
							            groupedValues.put(key, new ArrayList<>());
							        }  
							        groupedValues.get(key).add(value);
							    }
						}
						for (Map.Entry<Integer, List<Double>> entry : groupedValues.entrySet()) {
						    int botId = entry.getKey();
						    List<Double> timeDuration = entry.getValue();
						    double sum = 0.0;
						    int length = timeDuration.size();
						    for (double number : timeDuration) {
						        sum += number;
						    }   
						    double average = sum / length;
						    
						    JSONObject jsonObject = new JSONObject();
						    jsonObject.put("botId", botId);
						    jsonObject.put("average", average);
						    jsonObject.put("botName", dashboardMetricsWidgetsRepo.findBotNameByBotId(botId));
						    
						    list.add(jsonObject);
						}	
						Comparator<Object> comparator = new Comparator<Object>() {
						    @Override
						    public int compare(Object o1, Object o2) {
						        double avg1 = ((Map<String, Double>) o1).get("average");
						        double avg2 = ((Map<String, Double>) o2).get("average");
						        return Double.compare(avg2, avg1);
						    }
						};		
						list.sort(comparator);
						List<Object> resultList = list.subList(0, Math.min(list.size(), 5));
												
						ArrayList<String> labels = new ArrayList<>();
						ArrayList<HashMap<String, Object>> datasets = new ArrayList<>();
						HashMap<String, Object> dataset = new HashMap<>();
						ArrayList<Double> data = new ArrayList<>();
						for (int i = 0; i < resultList.size(); i++) {
							String botName = (String) ((JSONObject) resultList.get(i)).get("botName"); 
							double value = (double) ((JSONObject) resultList.get(i)).get("average");	
							labels.add((String) ((JSONObject) resultList.get(i)).get("botName"));
							data.add((double) ((JSONObject) resultList.get(i)).get("average"));
						}
						if(data.isEmpty()) {
							eachDashboardData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_NOT_FOUND);
						}
						else {
							eachDashboardData.put(Constants.MESSAGE, Constants.DASHBOARD_DATA_FOUND);
						}
						sampleData.put("labels", labels);
						dataset.put("data", data);
						datasets.add(dataset);
						sampleData.put("datasets", datasets);
						JSONObject sampleDataJson = new JSONObject(sampleData);
						eachDashboardData.put("widgetData", sampleDataJson);
				        
				        HashMap<String, Object> chartOptions = new HashMap<>();
				        HashMap<String, Object> plugins = new HashMap<>();
				        HashMap<String, Object> legend = new HashMap<>();
				        legend.put("position", "bottom");
				        plugins.put("legend", legend);
				        chartOptions.put("plugins", plugins);
				        JSONObject chartOptionsJson = new JSONObject(chartOptions);
				        eachDashboardData.put("chartOptions", chartOptionsJson);
				        
				        Map<String, Object> chartType = new HashMap<>();
				        chartType.put("filter", "widget");
				        chartType.put("name", "widget_type");
				        chartType.put("fieldType", "dropdown");
				        List<String> chartTypesList = new ArrayList<>();
				        chartTypesList.add("Bar");
				        chartTypesList.add("Pie");
				        chartTypesList.add("Doughnut");
				        chartType.put("types", chartTypesList);
				        chartType.put("label", "Chart Type");

				        Map<String, Object> department = new HashMap<>();
				        department.put("filter", "department");
				        department.put("name", "department");
				        department.put("fieldType", "dropdown");
				        List<String> departmentList = new ArrayList<>();
				        departmentList.add("All");
				        for(String eachDepartment:listOfdepatmentNames) {
				        	departmentList.add(eachDepartment);
				        }  
				        department.put("types", departmentList);
				        department.put("label", "Department");

				        List<Map<String, Object>> filterOptions = new ArrayList<>();
				        filterOptions.add(chartType);
				        filterOptions.add(department);
				        eachDashboardData.put("filterOptions", filterOptions);
				        
				        widgetsValueList.add(eachDashboardData);
					}
				}
				
			}
		}
		catch (Exception e) {
			log.error("There is an error while updating dashboard widgets " + e.getMessage());
			response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		response.put(Constants.MESSAGE, "Dashboard Metrics or Widgets Updated Successfully");
		response.put("code", ResponseCode.SUCCESS.getCode());
		response.put("data", widgetsValueList);
		return response;
	}

	@Override
	public Map<String, Object> fetchDashboardProjectWidgetValue(Long screenId) {
		Map<String, Object> response = new HashMap<>();
		List<Object> projectWidgetValueList = new ArrayList<>();
		List<DashboardMetricsWidgets> dashboardMetricsWidgets = dashboardMetricsWidgetsRepo.fetchWidgetsListByScreenId(screenId);
		try {
			for(DashboardMetricsWidgets eachwidget:dashboardMetricsWidgets) {
				if(eachwidget.getChildId() == 5) {
				HashMap<String, Object> projectWidgetData = new HashMap<>();	
				projectWidgetData.put("id", eachwidget.getId());
				projectWidgetData.put("childId",eachwidget.getChildId());			
				projectWidgetData.put("name",eachwidget.getName());
				projectWidgetData.put("widget_type",eachwidget.getWidgetType());
				
				List<Projects> listOfProjects = projectsRepository.fectchAllProjects();
				List<Object> listOfResourcesCountBasedOnProjects = new ArrayList<Object>();
				
				for(Projects eachProject :listOfProjects) {						
					String projectName = eachProject.getProjectName();
					Long id = eachProject.getId();
					Integer resourcesCount = resourcesRepository.getResourcesCount(id);
					HashMap<String, Object> eachProjectData = new HashMap<>();
					eachProjectData.put("projectId", id);
					eachProjectData.put("name", projectName);
					eachProjectData.put("value", resourcesCount);
					listOfResourcesCountBasedOnProjects.add(eachProjectData);		
				}	
				List<Object> sortedProjectsList = listOfResourcesCountBasedOnProjects.stream()
				        .sorted(Comparator.comparingInt(o -> -((Map<String, Integer>) o).get("value")))
				        .collect(Collectors.toList());
				projectWidgetData.put("widgetData", sortedProjectsList);
				projectWidgetValueList.add(projectWidgetData);
			}
		}
	}
	catch (Exception e) {
		log.error("There is an error while fetching project dashboard widget " + e.getMessage());
		response.put("code", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
		response.put("message", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
		return response;
	}
		response.put("widgets", projectWidgetValueList);
		return response;
	}
}
