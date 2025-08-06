package com.epsoft.ezflow.program.controller.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.TaskController;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.model.TaskCategory;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.service.TaskService;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class TaskControllerTest {

	@Mock
	private TaskService taskService;

	@InjectMocks
	private TaskController taskController;

	@Test
	public void testGetTask_success() {
		Long projectId = 1L;
		String timezone = "UTC";
		List<Tasks> response = new ArrayList<Tasks>();
		response.add(new Tasks());
		try {
			when(taskService.findTasksByProjectId(projectId, timezone)).thenReturn(response);
		} catch (Exception e) {
			e.printStackTrace();
		}

		// when
		ResponseEntity<?> result = taskController.fetchTask(projectId, timezone);
		// then
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
	}

	@Test
	public void testGetTask_exception() {
		Long projectId = 1L;
		String timezone = "UTC";
		try {
			when(taskService.findTasksByProjectId(projectId, timezone))
					.thenThrow(new IllegalArgumentException("Error occured while fetching programs"));
		} catch (Exception e) {
			e.printStackTrace();
		}

		// when
		ResponseEntity<?> result = taskController.fetchTask(projectId, timezone);

		// then
		assertEquals(HttpStatus.OK, result.getStatusCode());
//		System.out.println("This is block which is used in the form of the Embeeded server in the git lab");
		assertEquals(Constants.RECORD_NOT_FOUND, result.getBody());
	}

	@Test
	public void testFetchTaskByProjectIdAndTaskIdSuccess() throws Exception {
		Long projectId = 1L;
		Long taskId = 2L;
		String timezone = "UTC";

		List<Tasks> tasks = new ArrayList<>();
		Tasks task = new Tasks();
		task.setId(taskId);
		task.setProjectId(projectId);
		tasks.add(task);

		when(taskService.findTaskByProjectIdAndTaskId(projectId, taskId, timezone)).thenReturn(tasks);

		ResponseEntity<?> result = taskController.fetchTaskByProjectIdAndTaskId(projectId, taskId, timezone);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(tasks, result.getBody());
		
//		Http status codes 
//		200 (This is the code which we can used to handle the method of Save)
//		201(This is the code which is used to UnSaved methods)
//		202(To Handle the Exceptions in the form of Json)
//		404(This is the code which is used to file not found)
//		505(This is the code which is used to Handle the white label error )
	}

	@Test
	public void testFetchTaskByProjectIdAndTaskIdNoDataFound() throws Exception {
		Long projectId = 1L;
		Long taskId = 2L;
		String timezone = "UTC";
		when(taskService.findTaskByProjectIdAndTaskId(projectId, taskId, timezone)).thenReturn(new ArrayList<>());

		ResponseEntity<?> result = taskController.fetchTaskByProjectIdAndTaskId(projectId, taskId, timezone);
//         result.getBody();
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(new ArrayList<>(), result.getBody());
	}
	
	
	@Test
	public void testCreateTaskSuccess() {
		Tasks task = new Tasks();
		Map<String, Object> response = new HashMap<>();
		response.put("status", "success");

		when(taskService.saveTask(task)).thenReturn(response);

		ResponseEntity<Map<String, Object>> result = taskController.createTask(task);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
	}

	@Test
	public void testCreateTaskFailure() {
		Tasks task = new Tasks();
		Map<String, Object> response = new HashMap<>();
		response.put("status", "failure");

		when(taskService.saveTask(task)).thenReturn(response);

		ResponseEntity<Map<String, Object>> result = taskController.createTask(task);
        
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
	}
	
	@Test
	  public void testInsertTaskCategoriesSuccess() {
	    TaskCategory taskCategory = new TaskCategory();
	    taskCategory.setCategory("Test Category");

	    Map<String, Object> responseData = new HashMap<>();
	    responseData.put("status", "success");
	    responseData.put("data", taskCategory);

	    when(taskService.insertTaskCategories(taskCategory)).thenReturn(responseData);

	    ResponseEntity<Map<String, Object>> response = taskController.insertTaskCategories(taskCategory);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertEquals(responseData, response.getBody());
	  }

	  @Test
	  public void testInsertTaskCategoriesFailure() {
	    TaskCategory taskCategory = new TaskCategory();
	    taskCategory.setCategory("Test Category");

	    Map<String, Object> responseData = new HashMap<>();
	    responseData.put("status", "failure");
	    responseData.put("message", "Insertion failed");

	    when(taskService.insertTaskCategories(taskCategory)).thenReturn(responseData);

	    ResponseEntity<Map<String, Object>> response = taskController.insertTaskCategories(taskCategory);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertEquals(responseData, response.getBody());
	  }



	  
		@Test
		public void testResourceTaskCount() {
			Long projectId = 1L;
			List<Map<String, Object>> expected = new ArrayList<>();
			Map<String, Object> map1 = new HashMap<>();
			map1.put("userId", "ranjith.sigiri");
			map1.put("tasksCount", 2);
			expected.add(map1);
			Map<String, Object> map2 = new HashMap<>();
			map2.put("userId", "praveen.bokkala");
			map2.put("tasksCount", 2);
			expected.add(map2);

			when(taskService.resourceTasksCount(projectId)).thenReturn(expected);
			List<Map<String, Object>> actual = taskController.resourceTaskCount(projectId);

			assertEquals(expected.size(), actual.size());
			for (int i = 0; i < expected.size(); i++) {
				Map<String, Object> expectedMap = expected.get(i);
				Map<String, Object> actualMap = actual.get(i);
				assertEquals(expectedMap.get("userId"), actualMap.get("userId"));
				assertEquals(expectedMap.get("tasksCount"), actualMap.get("tasksCount"));
			}
		}
	}
