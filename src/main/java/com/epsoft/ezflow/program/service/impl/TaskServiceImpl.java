package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.TaskComments;
import com.epsoft.ezflow.program.model.TaskHistory;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.TaskCategoryRepo;
import com.epsoft.ezflow.program.repository.TaskCommentsRepository;
import com.epsoft.ezflow.program.repository.TaskHistoryRepo;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.service.TaskService;

@Service
public class TaskServiceImpl implements TaskService {

	public static Logger LOGGER = Logger.getLogger(TaskServiceImpl.class);

	@Autowired
	TasksRepository tasksRepository;

	@Autowired
	TaskCommentsRepository taskCommentsRepository;

	@Autowired
	TaskCategoryRepo taskCategoryRepo;

	@Autowired
	TaskHistoryRepo taskHistoryRepo;

	@Autowired
	FilesMetaDataRepository filesMetaDataRepository;

	@Autowired
	ProjectsRepository projectsRepository;

	/**
	 * this method used for save tasks.
	 */

	@Override
	public Map<String, Object> saveTask(Tasks task) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		try {
			task.setCreatedBy(userName);
			task.setLastModifiedBy(userName);
			task.setCreatedTimestamp(getCurrentTime());
			task.setLastModifiedTimestamp(getCurrentTime());
			task.setPercentageComplete(0);
			tasksRepository.save(task);
			addResourcetoProject(task.getProjectId(), task.getResources());
			response.put(Constants.MESSAGE, Constants.TASK_CREATED);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("There is an error while creating task " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}

		return response;
	}

	private void addResourcetoProject(Long projectId, String resources) {
		String userName = Utils.getUserName();
		Projects projectData = projectsRepository.findProjectById(projectId);
		List<String> finalResources = new ArrayList<String>();
		List<String> existingResources = projectData.getResources();
		String resourceList = String.join(", ", existingResources);
		if (!resourceList.contains(resources)) {
			finalResources.add(resources);
		}
		finalResources.addAll(existingResources);
		Optional<Projects> project = projectsRepository.findById(projectId);
		if (project.isPresent()) {
			Projects newProject = project.get();
			newProject.setResources(finalResources);
			newProject.setLastModifiedBy(userName);
			newProject.setLastModifiedTimestamp(getCurrentTime());
			projectsRepository.save(newProject);
		}
	}

	/**
	 * 
	 * @return date time to UTC format
	 */
	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

	/**
	 * this method used for fetchALL tasks
	 */
	@Override
	public List<Tasks> fetchAll(String timezone) {
		List<Tasks> tasks = tasksRepository.findAll();
		if (tasks != null) {

			tasks.forEach(x -> {
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					e.printStackTrace();
					LOGGER.error("Error occured while converting timestamp in fetchAll tasks");
				}
			});

		}
		return tasks;
	}

	/**
	 * this method used for delete tasks
	 */
	@Override
	public Map<String, Object> deleteTask(List<Tasks> tasks) {
		Map<String, Object> response = new HashMap<>();
		try {
			for (Tasks task : tasks) {
				tasksRepository.deleteById(task.getId());
			}
			response.put(Constants.MESSAGE, Constants.TASK_DELETED);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			response.put("messsage", "Failed to delete task");
		}
		return response;
	}

	/**
	 * this method used for update tasks
	 */
	@Override
	public Map<String, Object> updateTask(Tasks tasks) {
		Map<String, Object> response = new HashMap<>();
		TaskHistory history = new TaskHistory();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		LocalDateTime modifiedTimestamp = getCurrentTime();
		TaskComments existingComment = null;

		try {
			Optional<Tasks> task = tasksRepository.findById(tasks.getId());
			if (task.isPresent()) {
				tasksRepository.updateTask(tasks.getPercentageComplete(), tasks.getPriority(), tasks.getDescription(),
						tasks.getStatus(), tasks.getSummary(), modifiedTimestamp, userName, tasks.getId());
				if (tasks.getComments() != null) {
					List<TaskComments> comments = tasks.getComments();
					for (TaskComments comment : comments) {
						if (comment.getId() != null) {
							existingComment = taskCommentsRepository.findbyComment(comment.getId(), tasks.getId());
						}
						if (existingComment != null) {
							taskCommentsRepository.updateComment(comment.getComments(), userName, modifiedTimestamp,
									userEmail, comment.getId());
						} else {
							comment.setTaskId(tasks.getId());
							comment.setCreatedTimestamp(getCurrentTime());
							comment.setLastModifiedTimestamp(getCurrentTime());
							comment.setCreatedBy(userName);
							comment.setLastModifiedBy(userName);
							comment.setCreatedUserEmail(userEmail);
							comment.setLastModifiedUserEmail(userEmail);
							taskCommentsRepository.save(comment);
						}
					}
				}

				List<TaskHistory> list = new ArrayList<TaskHistory>();
				if (tasks.getPercentageComplete() != null) {
					String message = userName + " updated the percentage complete on "
							+ task.get().getLastModifiedTimestamp();
					history.setTaskId(tasks.getId());
					history.setCreatedBy(userName);
					history.setLastModifiedBy(userName);
					history.setMessage(message);
					history.setLastModifiedTimestamp(modifiedTimestamp);
					history.setCreatedTimestamp(modifiedTimestamp);
					history.setCreatedUserEmail(userEmail);
					history.setLastModifiedUserEmail(userEmail);
					list.add(history);
				}
				if (tasks.getPriority() != null) {
					TaskHistory history1 = new TaskHistory();
					String message = userName + " updated the priority on " + task.get().getLastModifiedTimestamp();
					history1.setTaskId(tasks.getId());
					history1.setCreatedBy(userName);
					history1.setLastModifiedBy(userName);
					history1.setMessage(message);
					history1.setLastModifiedTimestamp(modifiedTimestamp);
					history1.setCreatedTimestamp(modifiedTimestamp);
					history1.setCreatedUserEmail(userEmail);
					history1.setLastModifiedUserEmail(userEmail);
					list.add(history1);
				}
				if (tasks.getDescription() != null) {
					TaskHistory history2 = new TaskHistory();
					String message = userName + " updated the description on " + task.get().getLastModifiedTimestamp();
					history2.setTaskId(tasks.getId());
					history2.setCreatedBy(userName);
					history2.setLastModifiedBy(userName);
					history2.setMessage(message);
					history2.setLastModifiedTimestamp(modifiedTimestamp);
					history2.setCreatedTimestamp(modifiedTimestamp);
					history2.setCreatedUserEmail(userEmail);
					history2.setLastModifiedUserEmail(userEmail);
					list.add(history2);
				}
				if (tasks.getStatus() != null) {
					TaskHistory history3 = new TaskHistory();
					String message = userName + " updated the status on " + task.get().getLastModifiedTimestamp();
					history3.setTaskId(tasks.getId());
					history3.setCreatedBy(userName);
					history3.setLastModifiedBy(userName);
					history3.setMessage(message);
					history3.setLastModifiedTimestamp(modifiedTimestamp);
					history3.setCreatedTimestamp(modifiedTimestamp);
					history3.setCreatedUserEmail(userEmail);
					history3.setLastModifiedUserEmail(userEmail);
					list.add(history3);
				}

				for (TaskHistory thistory : list) {
					taskHistoryRepo.save(thistory);
				}

				// taskHistoryRepo.saveAll(list);
				response.put(Constants.MESSAGE, Constants.TASK_UPDATED);
			}

		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			response.put("messsage", "Failed to update task");
		}
		return response;
	}

	@Override
	public List<Tasks> findTasksByProjectId(Long projectId, String timezone) throws Exception {
		List<Tasks> tasks = tasksRepository.findByProjectId(projectId);
		/*
		 * for (Tasks task : tasks) {
		 * task.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(task.
		 * getCreatedTimestamp(), timezone));
		 * task.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(task.
		 * getLastModifiedTimestamp(), timezone)); }
		 */
		if (tasks != null) {

			tasks.forEach(x -> {
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
				} catch (Exception e) {
					e.printStackTrace();
					LOGGER.error("Error occured while converting timestamp in fetchAll tasks");
				}
			});

		}

		return tasks;
	}

	@Override
	public List<TaskCategory> fetchCategories() {
		List<TaskCategory> list = taskCategoryRepo.findAll();
		return list;
	}

}
