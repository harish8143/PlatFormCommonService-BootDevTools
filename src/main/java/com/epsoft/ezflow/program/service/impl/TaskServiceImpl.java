package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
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

}
