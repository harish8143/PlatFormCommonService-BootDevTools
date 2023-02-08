package com.epsoft.ezflow.program.servcie.impl.test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.epsoft.ezflow.program.model.TaskComments;
import com.epsoft.ezflow.program.model.TaskHistory;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.TasksRepository;
import com.epsoft.ezflow.program.service.impl.TaskServiceImpl;

@ExtendWith(MockitoExtension.class)
public class TaskServiceImplTest {

	@Mock
	private TasksRepository tasksRepository;

	@InjectMocks
	private TaskServiceImpl taskService;

	@Test
	public void testFindTaskByProjectIdAndTaskId() throws Exception {
		Long projectId = 1L;
		Long taskId = 2L;
		String timezone = "UTC";

		TaskComments taskComments = new TaskComments();
		taskComments.setCreatedTimestamp(LocalDateTime.now());
		taskComments.setLastModifiedTimestamp(LocalDateTime.now());

		List<TaskComments> taskCommentsList = new ArrayList<>();
		taskCommentsList.add(taskComments);

		TaskHistory taskHistory = new TaskHistory();
		taskHistory.setCreatedTimestamp(LocalDateTime.now());
		taskHistory.setLastModifiedTimestamp(LocalDateTime.now());

		List<TaskHistory> taskHistoryList = new ArrayList<>();
		taskHistoryList.add(taskHistory);

		Tasks task = new Tasks();
		task.setProjectId(projectId);
		task.setId(taskId);
		task.setCreatedTimestamp(LocalDateTime.now());
		task.setLastModifiedTimestamp(LocalDateTime.now());
		task.setComments(taskCommentsList);
		task.setHistory(taskHistoryList);

		List<Tasks> taskList = new ArrayList<>();
		taskList.add(task);

		when(tasksRepository.findTaskByProjectIdAndTaskId(projectId, taskId)).thenReturn(taskList);

		List<Tasks> result = taskService.findTaskByProjectIdAndTaskId(projectId, taskId, timezone);

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(task.getProjectId(), result.get(0).getProjectId());
		assertEquals(task.getId(), result.get(0).getId());
	}

	@Test
	public void testFindTaskByProjectIdAndTaskId_NoTasksFound() throws Exception {
		Long projectId = 1L;
		Long taskId = 2L;
		String timezone = "UTC";

		when(tasksRepository.findTaskByProjectIdAndTaskId(projectId, taskId)).thenReturn(null);

		List<Tasks> result = taskService.findTaskByProjectIdAndTaskId(projectId, taskId, timezone);

		assertNull(result);
	}

}