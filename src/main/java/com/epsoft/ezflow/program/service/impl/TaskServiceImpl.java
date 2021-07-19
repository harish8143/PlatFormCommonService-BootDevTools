package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.service.TaskService;

@Service
public class TaskServiceImpl implements TaskService {

	public static Logger LOGGER = Logger.getLogger(TaskServiceImpl.class);

	@Autowired
	TasksRepository tasksRepository;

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

	public static LocalDateTime getCurrentTime() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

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

	@Override
	public Map<String, Object> deleteProject(List<Tasks> tasks) {
		Map<String, Object> response = new HashMap<>();
		try {
		for (Tasks task : tasks) {
			tasksRepository.deleteById(task.getId());
		}
		response.put(Constants.MESSAGE, Constants.TASK_DELETED);
		}catch(Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			response.put("messsage", "Failed to delete");
		}
		return response;
	}

}
