
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
		System.out.println("This is the formation in the json format");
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
	
	
	
	@Test
	public void testResourceTasksCountWithValidProjectId() {

		Long projectId = 1L;
		Object resource1 = "ranjith.sigiri";
		Object resource2 = "praveen.bokkala";
		List<Object> resourcesList = Arrays.asList(resource1, resource2);

		when(tasksRepository.fetchResourcesByProjectId(projectId)).thenReturn(resourcesList);
		when(tasksRepository.isresourcesPresent(projectId, resource1)).thenReturn(Arrays.asList(resource1));
		when(tasksRepository.isresourcesPresent(projectId, resource2)).thenReturn(Arrays.asList(resource2));
		when(tasksRepository.resourceTasksCount(projectId, resource1)).thenReturn(2);
		when(tasksRepository.resourceTasksCount(projectId, resource2)).thenReturn(0);

		List<Map<String, Object>> response = taskService.resourceTasksCount(projectId);
		assertEquals(2, response.size());

		Map<String, Object> expectedMap1 = new HashMap<>();
		expectedMap1.put("userId", resource1);
		expectedMap1.put("taskCount", 2);
		Map<String, Object> expectedMap2 = new HashMap<>();
		expectedMap2.put("userId", resource2);
		expectedMap2.put("taskCount", 0);

		assertEquals(expectedMap1, response.get(0));
		assertEquals(expectedMap2, response.get(1));
	}

	@Test
	public void testResourceTasksCountWithNoResources() {

		Long projectId = 1L;
		List<Object> resourcesList = new ArrayList<>();

		when(tasksRepository.fetchResourcesByProjectId(projectId)).thenReturn(resourcesList);
		List<Map<String, Object>> response = taskService.resourceTasksCount(projectId);
		assertEquals(0, response.size());
	}

	@Test
	public void testResourceTasksCountWithNullTasks() {
		Long projectId = 1L;
		Object resource = "ranjith.sigiri";
		List<Object> resourcesList = Arrays.asList(resource);

		when(tasksRepository.fetchResourcesByProjectId(projectId)).thenReturn(resourcesList);
		when(tasksRepository.isresourcesPresent(projectId, resource)).thenReturn(Arrays.asList(resource));
		when(tasksRepository.resourceTasksCount(projectId, resource)).thenReturn(null);

		List<Map<String, Object>> response = taskService.resourceTasksCount(projectId);
		assertEquals(1, response.size());

		Map<String, Object> expectedMap = new HashMap<>();
		expectedMap.put("userId", resource);
		expectedMap.put("taskCount", 0);

		assertEquals(expectedMap, response.get(0));
	}

}