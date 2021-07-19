package com.epsoft.ezflow.program.service;

import java.util.List;
import java.util.Map;

import com.epsoft.ezflow.program.model.Tasks;

public interface TaskService {

	public Map<String, Object> saveTask(Tasks task);

	public List<Tasks> fetchAll(String timezone);

	public Map<String, Object> deleteProject(List<Tasks> tasks);

}
