package com.epsoft.ezflow.program.service;

import java.util.List;
import java.util.Map;

import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.Tasks;

public interface TaskService {

	public Map<String, Object> saveTask(Tasks task);

	public List<Tasks> fetchAll(String timezone);

	public Map<String, Object> deleteTask(List<Tasks> tasks);

	public Map<String, Object> updateTask(Tasks tasks);

	public List<Tasks> findTasksByProjectId(Long projectId, String timezone) throws Exception;

	public List<TaskCategory> fetchCategories();

	public List<TaskCategory> fetchTaskCategoriesByProject(Long projectId);
	
	public List<Tasks> findTaskByProjectIdAndTaskId(Long projectId, Long taskId, String timezone) throws Exception;
	
	public Map<String, Object> insertTaskCategories(TaskCategory taskCategory);
	
	public List<Map<String, Object>> resourceTasksCount(Long projectId);
	
	

}
