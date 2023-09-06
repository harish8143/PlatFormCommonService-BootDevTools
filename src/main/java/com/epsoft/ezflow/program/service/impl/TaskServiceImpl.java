package com.epsoft.ezflow.program.service.impl;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.ResponseCode;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.ProjectRecentActivities;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.TaskComments;
import com.epsoft.ezflow.program.model.TaskHistory;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.ProjectRecentActivitiesRepo;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.ResourcesRepository;
import com.epsoft.ezflow.program.repository.TaskCategoryRepo;
import com.epsoft.ezflow.program.repository.TaskCommentsRepository;
import com.epsoft.ezflow.program.repository.TaskHistoryRepo;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.service.TaskService;

/**
 * this service implementation class provides task services operations
 * 
 * @author harish.reddi
 *
 */
@Service
@Log4j2
@Configuration
@RefreshScope
public class TaskServiceImpl implements TaskService {

	@Autowired
	TasksRepository tasksRepository;

	@Autowired
	TaskCommentsRepository taskCommentsRepository;

	@Autowired
	TaskCategoryRepo taskCategoryRepo;

	@Autowired
	TaskHistoryRepo taskHistoryRepo;

	@Autowired
	ProjectsRepository projectsRepository;

	@Autowired
	ResourcesRepository resourcesRepository;
	
	@Autowired
	ProjectRecentActivitiesRepo projectRecentActivitiesRepo;

	/**
	 * this method used for save tasks.
	 * 
	 * @param task
	 */

	@Override
	public Map<String, Object> saveTask(Tasks task) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		try {
			task.setCreatedBy(userName);
			task.setLastModifiedBy(userName);
			task.setCreatedTimestamp(getCurrentTime());
			task.setLastModifiedTimestamp(getCurrentTime());
			task.setPercentageComplete(0);
			tasksRepository.save(task);
			addResourcetoProject(task.getProjectId(), task.getResources(), task.getId());
			ProjectRecentActivities taskCreation = new ProjectRecentActivities();
			String message = "Created the task "+task.getTaskName();
			taskCreation.setProjectId(task.getProjectId());
			taskCreation.setActivity(message);
			taskCreation.setLastModifiedByEmail(userEmail);
			taskCreation.setLastModifiedUsername(userName);
			taskCreation.setLastModifiedTimestamp(getCurrentTime());
			projectRecentActivitiesRepo.save(taskCreation);
			
			response.put(Constants.MESSAGE, Constants.TASK_CREATED);
			response.put("code", ResponseCode.SUCCESS.getCode());	
			response.put( "taskId"  ,task.getId() );
			response.put( "taskName"  ,task.getTaskName());
			
		} catch (Exception e) {
			//e.printStackTrace();
			log.error("There is an error while creating task " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}

		return response;
	}

	/**
	 * adding task assigned resources to project resources
	 * 
	 * @param projectId
	 * @param resources
	 * @param taskId
	 */
	private void addResourcetoProject(Long projectId, String resources, Long taskId) {
		/*
		 * String userName = Utils.getUserName(); Projects projectData =
		 * projectsRepository.findProjectById(projectId); List<String> finalResources =
		 * new ArrayList<String>(); List<String> existingResources =
		 * projectData.getResources(); String resourceList = String.join(", ",
		 * existingResources); if (!resourceList.contains(resources)) {
		 * finalResources.add(resources); } finalResources.addAll(existingResources);
		 * Optional<Projects> project = projectsRepository.findById(projectId); if
		 * (project.isPresent()) { Projects newProject = project.get();
		 * newProject.setResources(finalResources);
		 * newProject.setLastModifiedBy(userName);
		 * newProject.setLastModifiedTimestamp(getCurrentTime());
		 * projectsRepository.save(newProject); }
		 */

		String userName = Utils.getUserName();
		Resources saveResource = new Resources();
		List<Resources> resourceData = resourcesRepository.findByProjectId(projectId);
		List<String> existingResources = new ArrayList<String>();
		for (Resources resource : resourceData) {
			existingResources.add(resource.getResource());
		}
		String resourceList = String.join(", ", existingResources);
		if (!resourceList.contains(resources)) {
			saveResource.setProjectId(projectId);
			saveResource.setTaskId(taskId);
			saveResource.setResource(resources);
			saveResource.setAccess("Task");
			saveResource.setCreatedBy(userName);
			saveResource.setLastModifiedBy(userName);
			saveResource.setCreatedTimestamp(getCurrentTime());
			saveResource.setLastModifiedTimestamp(getCurrentTime());
			resourcesRepository.save(saveResource);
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
	 * 
	 * @param timezone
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
					//e.printStackTrace();
					log.error("Error occured while converting timestamp in fetchAll tasks");
				}
			});

		}
		return tasks;
	}

	/**
	 * this method used for delete list of tasks
	 */
	@Override
	public Map<String, Object> deleteTask(List<Tasks> tasks) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		try {
			for (Tasks task : tasks) {
				Tasks taskDetails = tasksRepository.getTaskDetailsById(task.getId());
				
				ProjectRecentActivities taskDelete = new ProjectRecentActivities();
				String message = "Deleted the task "+ taskDetails.getTaskName();
				taskDelete.setProjectId(taskDetails.getProjectId());
				taskDelete.setActivity(message);
				taskDelete.setLastModifiedByEmail(userEmail);
				taskDelete.setLastModifiedUsername(userName);
				taskDelete.setLastModifiedTimestamp(getCurrentTime());
				projectRecentActivitiesRepo.save(taskDelete);
				tasksRepository.deleteById(task.getId());
			}
			response.put(Constants.MESSAGE, Constants.TASK_DELETED);
		} catch (Exception e) {
			//e.printStackTrace();
			log.error("Error occured while deleting the Task "+e.getMessage());
			response.put("messsage", "Failed to delete task");
		}
		return response;
	}

	/**
	 * this method used for update tasks,adding comments , show history and
	 * attachments
	 * 
	 * @param tasks
	 */
	@Override
	public Map<String, Object> updateTask(Tasks tasks) {
		Map<String, Object> response = new HashMap<>();
		TaskHistory history = new TaskHistory();
		String userName = Utils.getUserName();
		String userEmail = Utils.getUserIdFromContext();
		LocalDateTime modifiedTimestamp = getCurrentTime();
		TaskComments existingComment = null;
		List<TaskHistory> list = new ArrayList<TaskHistory>();
		List<ProjectRecentActivities> listOfProjectTaskRecentActivites = new ArrayList<ProjectRecentActivities>();

		try {
			Optional<Tasks> task = tasksRepository.findById(tasks.getId());
			if (task.isPresent()) {
				tasksRepository.updateTask(tasks.getPercentageComplete(), tasks.getPriority(), tasks.getDescription(),
						tasks.getStatus(), tasks.getSummary(), modifiedTimestamp, userName, tasks.getId(),tasks.getEndDate(),
						tasks.getResources(),tasks.getTaskName(), tasks.getTaskCategory(),tasks.getCorrelationID(),tasks.getProcess() );
				addResourcetoProject(tasks.getProjectId(), tasks.getResources(), tasks.getId());
				if (tasks.getComments() != null) {
					List<TaskComments> comments = tasks.getComments();
					for (TaskComments comment : comments) {
						if (comment.getId() != null) {
							existingComment = taskCommentsRepository.findbyComment(comment.getId(), tasks.getId());
						}
						if (existingComment != null) {
							taskCommentsRepository.updateComment(comment.getComments(), userName, modifiedTimestamp,
									userEmail, comment.getId());
							if (comment.getComments() != null
									&& !existingComment.getComments().equals(comment.getComments())) {
								
//								ProjectRecentActivities projectTaskComment = new ProjectRecentActivities();
//								String activity = "Updated comment in "+tasks.getTaskName()+" task ";
//								projectTaskComment.setProjectId(tasks.getProjectId());
//								projectTaskComment.setActivity(activity);
//								projectTaskComment.setLastModifiedByEmail(userEmail);
//								projectTaskComment.setLastModifiedUsername(userName);
//								projectTaskComment.setLastModifiedTimestamp(getCurrentTime());
//								listOfProjectTaskRecentActivites.add(projectTaskComment);
								
								
								TaskHistory commentHistory1 = new TaskHistory();
								String message = userName + " updated the comment on ";
								commentHistory1.setTaskId(tasks.getId());
								commentHistory1.setCreatedBy(userName);
								commentHistory1.setLastModifiedBy(userName);
								commentHistory1.setMessage(message);
								commentHistory1.setLastModifiedTimestamp(modifiedTimestamp);
								commentHistory1.setCreatedTimestamp(modifiedTimestamp);
								commentHistory1.setCreatedUserEmail(userEmail);
								commentHistory1.setLastModifiedUserEmail(userEmail);
								list.add(commentHistory1);

							}

						} else {
							comment.setTaskId(tasks.getId());
							comment.setCreatedTimestamp(getCurrentTime());
							comment.setLastModifiedTimestamp(getCurrentTime());
							comment.setCreatedBy(userName);
							comment.setLastModifiedBy(userName);
							comment.setCreatedUserEmail(userEmail);
							comment.setLastModifiedUserEmail(userEmail);
							taskCommentsRepository.save(comment);
							
//							ProjectRecentActivities projectTaskComments = new ProjectRecentActivities();
//							String activity = "Added comment in "+tasks.getTaskName()+" task";
//							projectTaskComments.setProjectId(tasks.getProjectId());
//							projectTaskComments.setActivity(activity);
//							projectTaskComments.setLastModifiedByEmail(userEmail);
//							projectTaskComments.setLastModifiedUsername(userName);
//							projectTaskComments.setLastModifiedTimestamp(getCurrentTime());
//							listOfProjectTaskRecentActivites.add(projectTaskComments);
							
							TaskHistory commentHistory = new TaskHistory();
							String message = userName + " updated the comment on ";
							commentHistory.setTaskId(tasks.getId());
							commentHistory.setCreatedBy(userName);
							commentHistory.setLastModifiedBy(userName);
							commentHistory.setMessage(message);
							commentHistory.setLastModifiedTimestamp(modifiedTimestamp);
							commentHistory.setCreatedTimestamp(modifiedTimestamp);
							commentHistory.setCreatedUserEmail(userEmail);
							commentHistory.setLastModifiedUserEmail(userEmail);
							list.add(commentHistory);
						}
					}
				}
				
				if (tasks.getTaskName() != null && !task.get().getTaskName().equals(tasks.getTaskName())) {
					ProjectRecentActivities projectTaskName = new ProjectRecentActivities();
					String activity = "Updated the task name from "+task.get().getTaskName()+" to "+tasks.getTaskName();
					projectTaskName.setProjectId(tasks.getProjectId());
					projectTaskName.setActivity(activity);
					projectTaskName.setLastModifiedByEmail(userEmail);
					projectTaskName.setLastModifiedUsername(userName);
					projectTaskName.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskName);
					
					
					TaskHistory history8 = new TaskHistory();
					String message = userName + " updated the taskname on ";
					history8.setTaskId(tasks.getId());
					history8.setCreatedBy(userName);
					history8.setLastModifiedBy(userName);
					history8.setMessage(message);
					history8.setLastModifiedTimestamp(modifiedTimestamp);
					history8.setCreatedTimestamp(modifiedTimestamp);
					history8.setCreatedUserEmail(userEmail);
					history8.setLastModifiedUserEmail(userEmail);
					list.add(history8);
				}
				int perc = task.get().getPercentageComplete();
				// if( perc == 0);
				if (tasks.getPercentageComplete() != 0 && perc != tasks.getPercentageComplete()) {
//					ProjectRecentActivities projectTaskPercentage = new ProjectRecentActivities();
//					String activity = "Updated the " +tasks.getTaskName()+ " task percenatge from " + perc + "% to " +  tasks.getPercentageComplete()+ "% ";
//					projectTaskPercentage.setProjectId(tasks.getProjectId());
//					projectTaskPercentage.setActivity(activity);
//					projectTaskPercentage.setLastModifiedByEmail(userEmail);
//					projectTaskPercentage.setLastModifiedUsername(userName);
//					projectTaskPercentage.setLastModifiedTimestamp(getCurrentTime());
//					listOfProjectTaskRecentActivites.add(projectTaskPercentage);
	
					String message = userName + " updated the percentage complete on ";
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
				if (tasks.getPriority() != null && !task.get().getPriority().equals(tasks.getPriority())) {
					ProjectRecentActivities projectTaskPriority = new ProjectRecentActivities();
					String activity = "Updated the "+tasks.getTaskName()+ " task priority from "+task.get().getPriority()+" to "+tasks.getPriority();
					projectTaskPriority.setProjectId(tasks.getProjectId());
					projectTaskPriority.setActivity(activity);
					projectTaskPriority.setLastModifiedByEmail(userEmail);
					projectTaskPriority.setLastModifiedUsername(userName);
					projectTaskPriority.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskPriority);
					
					
					TaskHistory history1 = new TaskHistory();
					String message = userName + " updated the priority on ";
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
				if (tasks.getDescription() != null && !task.get().getDescription().equals(tasks.getDescription())) {
					ProjectRecentActivities projectTaskDescription = new ProjectRecentActivities();
					String activity = "Updated the "+tasks.getTaskName()+" task description";
					projectTaskDescription.setProjectId(tasks.getProjectId());
					projectTaskDescription.setActivity(activity);
					projectTaskDescription.setLastModifiedByEmail(userEmail);
					projectTaskDescription.setLastModifiedUsername(userName);
					projectTaskDescription.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskDescription);
					
					
					TaskHistory history2 = new TaskHistory();
					String message = userName + " updated the description on ";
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
				if (tasks.getStatus() != null && !task.get().getStatus().equals(tasks.getStatus())) {
					ProjectRecentActivities projectTaskStatus = new ProjectRecentActivities();
					String activity = "Updated the "+tasks.getTaskName()+ " task status from "+task.get().getStatus()+" to "+ tasks.getStatus();
					projectTaskStatus.setProjectId(tasks.getProjectId());
					projectTaskStatus.setActivity(activity);
					projectTaskStatus.setLastModifiedByEmail(userEmail);
					projectTaskStatus.setLastModifiedUsername(userName);
					projectTaskStatus.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskStatus);
					
					
					TaskHistory history3 = new TaskHistory();
					String message = userName + " updated the status on ";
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
				String dbsummary = "";
				if (task.get().getSummary() != null) {
					dbsummary = task.get().getSummary();
				}
				String usersummary = "";
				if (tasks.getSummary() != null) {
					usersummary = tasks.getSummary();
				}
				if (!dbsummary.equals(usersummary)) {
					TaskHistory history4 = new TaskHistory();
					String message = userName + " updated the summary on ";
					history4.setTaskId(tasks.getId());
					history4.setCreatedBy(userName);
					history4.setLastModifiedBy(userName);
					history4.setMessage(message);
					history4.setLastModifiedTimestamp(modifiedTimestamp);
					history4.setCreatedTimestamp(modifiedTimestamp);
					history4.setCreatedUserEmail(userEmail);
					history4.setLastModifiedUserEmail(userEmail);
					list.add(history4);
				}
				SimpleDateFormat sf = new SimpleDateFormat("dd-MM-yyyy");
				if (tasks.getEndDate() != null && ! sf.format(task.get().getEndDate()).equals(sf.format(tasks.getEndDate()))) {
					ProjectRecentActivities projectTaskEndDate = new ProjectRecentActivities();
					String activity = "Updated the "+tasks.getTaskName()+" task due date from "+task.get().getEndDate()+" to "+tasks.getEndDate();
					projectTaskEndDate.setProjectId(tasks.getProjectId());
					projectTaskEndDate.setActivity(activity);
					projectTaskEndDate.setLastModifiedByEmail(userEmail);
					projectTaskEndDate.setLastModifiedUsername(userName);
					projectTaskEndDate.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskEndDate);
					
					TaskHistory history5 = new TaskHistory();
					String message = userName + " updated the end date on ";
					history5.setTaskId(tasks.getId());
					history5.setCreatedBy(userName);
					history5.setLastModifiedBy(userName);
					history5.setMessage(message);
					history5.setLastModifiedTimestamp(modifiedTimestamp);
					history5.setCreatedTimestamp(modifiedTimestamp);
					history5.setCreatedUserEmail(userEmail);
					history5.setLastModifiedUserEmail(userEmail);
					list.add(history5);
				}
				
				if (tasks.getResources() != null && !task.get().getResources().equals(tasks.getResources())) {
					ProjectRecentActivities projectTaskResources = new ProjectRecentActivities();
					String activity = "Updated the "+tasks.getTaskName()+" resources";
					projectTaskResources.setProjectId(tasks.getProjectId());
					projectTaskResources.setActivity(activity);
					projectTaskResources.setLastModifiedByEmail(userEmail);
					projectTaskResources.setLastModifiedUsername(userName);
					projectTaskResources.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskResources);
					
					
					TaskHistory history6 = new TaskHistory();
					String message = userName + " updated the resources on ";
					history6.setTaskId(tasks.getId());
					history6.setCreatedBy(userName);
					history6.setLastModifiedBy(userName);
					history6.setMessage(message);
					history6.setLastModifiedTimestamp(modifiedTimestamp);
					history6.setCreatedTimestamp(modifiedTimestamp);
					history6.setCreatedUserEmail(userEmail);
					history6.setLastModifiedUserEmail(userEmail);
					list.add(history6);
				}
				
				if (tasks.getTaskCategory() != null && !task.get().getTaskCategory().equals(tasks.getTaskCategory())) {
					ProjectRecentActivities projectTaskCategory = new ProjectRecentActivities();
					String activity = "Updated the "+tasks.getTaskName()+" task category from "+task.get().getTaskCategory()+" to "+tasks.getTaskCategory();
					projectTaskCategory.setProjectId(tasks.getProjectId());
					projectTaskCategory.setActivity(activity);
					projectTaskCategory.setLastModifiedByEmail(userEmail);
					projectTaskCategory.setLastModifiedUsername(userName);
					projectTaskCategory.setLastModifiedTimestamp(getCurrentTime());
					listOfProjectTaskRecentActivites.add(projectTaskCategory);
					
					TaskHistory history7 = new TaskHistory();
					String message = userName + " updated the Task Category on ";
					history7.setTaskId(tasks.getId());
					history7.setCreatedBy(userName);
					history7.setLastModifiedBy(userName);
					history7.setMessage(message);
					history7.setLastModifiedTimestamp(modifiedTimestamp);
					history7.setCreatedTimestamp(modifiedTimestamp);
					history7.setCreatedUserEmail(userEmail);
					history7.setLastModifiedUserEmail(userEmail);
					list.add(history7);
				}

				for (ProjectRecentActivities eachRecentActivity : listOfProjectTaskRecentActivites) {
					projectRecentActivitiesRepo.save(eachRecentActivity);
				}
				
				for (TaskHistory thistory : list) {
					taskHistoryRepo.save(thistory);
				}

				// taskHistoryRepo.saveAll(list);
				response.put(Constants.MESSAGE, Constants.TASK_UPDATED);
			}

		} catch (Exception e) {
			//e.printStackTrace();
			log.error("error occured while updating the task "+e.getMessage());
			response.put("messsage", "Failed to update task");
		}
		return response;
	}

	/**
	 * this method used for fetch all tasks,comments,history based on projectId and
	 * timezone
	 * 
	 * @param projectId, timezone
	 */

	@Override
	public List<Tasks> findTasksByProjectId(Long projectId, String timezone) throws Exception {
		List<Tasks> tasks = tasksRepository.findByProjectId(projectId);

		if (tasks != null) {

			tasks.forEach(x -> {
				x.setComments(null);
				x.setHistory(null);
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
					x.getComments().forEach(c -> {
						try {
							c.setCreatedTimestamp(
									TimezoneConverter.getLocalDateTime(c.getCreatedTimestamp(), timezone));
							c.setLastModifiedTimestamp(
									TimezoneConverter.getLocalDateTime(c.getLastModifiedTimestamp(), timezone));
						} catch (Exception e) {
							//e.printStackTrace();
							log.error("Error occured while converting timestamp in fetchAll comments");
						}
					});
					x.getHistory().forEach(h -> {
						try {
							h.setCreatedTimestamp(
									TimezoneConverter.getLocalDateTime(h.getCreatedTimestamp(), timezone));
							h.setLastModifiedTimestamp(
									TimezoneConverter.getLocalDateTime(h.getLastModifiedTimestamp(), timezone));
						} catch (Exception e) {
							//e.printStackTrace();
							log.error("Error occured while converting timestamp in fetchAll history");
						}

					});
				} catch (Exception e) {
					//e.printStackTrace();
					log.error("Error occured while converting timestamp in fetchAll tasks");
				}
			});

		}

		return tasks;
	}

	/**
	 * this method used for fetch all task categories
	 */
	@Override
	public List<TaskCategory> fetchCategories() {
		List<TaskCategory> list = taskCategoryRepo.findAll();
		return list;
	}
	
	@Override
	public List<TaskCategory> fetchTaskCategoriesByProject(Long projectId) {
		List<TaskCategory> resultlist = new ArrayList<>();
		List<String> categorylist= tasksRepository.findTaskCategoryByproject(projectId);
		List<TaskCategory> list = taskCategoryRepo.findAll();
		List<String> TargetList = new ArrayList<>();
		TargetList.add("RPA Design");
		TargetList.add("As-Is Process");
		TargetList.add("To-Be Process");
		list.stream().forEach(x->{
			if(categorylist.contains(x.getCategory()) && TargetList.contains(x.getCategory()))
			{
				x.setDisplay("false");
				
			}else {
				x.setDisplay("true");
			}
		});
		// TODO Auto-generated method stub
		return list;
	}

	
	
	
	
	@Override
	public List<Tasks> findTaskByProjectIdAndTaskId(Long projectId,Long taskId, String timezone) throws Exception {
		List<Tasks> task = tasksRepository.findTaskByProjectIdAndTaskId(projectId,taskId);

		if (task != null) {

			task.forEach(x -> {
				try {
					x.setLastModifiedTimestamp(
							TimezoneConverter.getLocalDateTime(x.getLastModifiedTimestamp(), timezone));
					x.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(x.getCreatedTimestamp(), timezone));
					x.getComments().forEach(c -> {
						try {
							c.setCreatedTimestamp(
									TimezoneConverter.getLocalDateTime(c.getCreatedTimestamp(), timezone));
							c.setLastModifiedTimestamp(
									TimezoneConverter.getLocalDateTime(c.getLastModifiedTimestamp(), timezone));
						} catch (Exception e) {
							//e.printStackTrace();
							log.error("Error occured while converting timestamp in fetchAll comments");
						}
					});
					x.getHistory().forEach(h -> {
						try {
							h.setCreatedTimestamp(
									TimezoneConverter.getLocalDateTime(h.getCreatedTimestamp(), timezone));
							h.setLastModifiedTimestamp(
									TimezoneConverter.getLocalDateTime(h.getLastModifiedTimestamp(), timezone));
						} catch (Exception e) {
							//e.printStackTrace();
							log.error("Error occured while converting timestamp in fetchAll history");
						}

					});
				} catch (Exception e) {
					//e.printStackTrace();
					log.error("Error occured while converting timestamp in fetchAll tasks");
				}
			});

		}

		return task;
	}
	
	
	@Override
	public Map<String, Object> insertTaskCategories(TaskCategory taskCategory) {
		Map<String, Object> response = new HashMap<>();
		String userName = Utils.getUserName();
		String category = taskCategory.getCategory();
		
		List<TaskCategory> list = taskCategoryRepo.findAll();
		List<String> categoriesList = new ArrayList<>();
		
		list.forEach(x -> {
			categoriesList.add(x.getCategory().toLowerCase());
		});
		
		try {
			if(!(categoriesList.contains(category.toLowerCase()))) {
				
				LocalDateTime modifiedTimestamp = getCurrentTime();
				taskCategory.setCategory(taskCategory.getCategory());
				taskCategory.setEmailId(taskCategory.getEmailId());
				taskCategory.setCreatedBy(userName);
				taskCategory.setLastModifiedBy(userName);
				taskCategory.setCreatedTimestamp(modifiedTimestamp);
				taskCategory.setLastModifiedTimestamp(modifiedTimestamp);
				taskCategoryRepo.save(taskCategory);
				response.put(Constants.MESSAGE, Constants.CATEGORY_CREATED);
				response.put("code", ResponseCode.SUCCESS.getCode());
			}
			else {
				log.error("The caterory is already exists" );
				response.put("errorCode",ProgramErrorCodes.CATEGORY_EXISTED.getErrorCode() );
				response.put("errorMessage",ProgramErrorCodes.CATEGORY_EXISTED.getErrorMsg() );
			}
		}
			
		catch(Exception e) {
			log.error("There is an error while creating catergory " + e.getMessage());
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		
		}
		
			
		
		return response;
		
		}

	
		@Override
		public List<Map<String, Object>> resourceTasksCount(Long projectId) {
			List<Map<String, Object>> response = new ArrayList<>();
			List<Object> resourcesList = tasksRepository.fetchResourcesByProjectId(projectId);
			try {
				for (Object eachResource : resourcesList) {
					HashMap<String, Object> map = new HashMap<>();
					List<Object> resource = tasksRepository.isresourcesPresent(projectId, eachResource);
					if (resource.isEmpty()) {
						map.put("userId", eachResource);
						map.put("taskCount", 0);
						response.add(map);
					} else {
						Integer tasks = tasksRepository.resourceTasksCount(projectId, eachResource);
						map.put("userId", eachResource);
						map.put("taskCount", tasks);
						response.add(map);
					}
				}
			} catch (Exception e) {
				log.error("There is an error while fetching the count of each resource task" + e.getMessage());
			}

			return response;
		}

}
