package com.epsoft.ezflow.program.repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Tasks;

@Repository
public interface TasksRepository extends JpaRepository<Tasks, Long> {

	@Transactional
	@Modifying
	@Query(value = "update tasks set percentage =?1, priority =?2, description =?3, status =?4, summary =?5, last_modified_timestamp =?6 , last_modified_by =?7,"
			+ "end_date=?9, resources=?10, task_name=?11, task_category=?12, correlation_id=?13, process=?14 where id =?8", nativeQuery = true)
	public void updateTask(Integer percentageComplete, String priority, String description, String status,
			String summary, LocalDateTime modifiedTimestamp, String userName, Long id,Date endDate,String resources,
			String taskName,String taskCategory,String correlationID,String process);

	@Query(value = "select * from tasks where project_id = ?1 order by id desc", nativeQuery = true)
	public List<Tasks> findByProjectId(Long projectId);
	
	@Query(value = "select task_category from tasks where project_id = ?1", nativeQuery = true)
	List<String> findTaskCategoryByproject(Long projectId);
	
	@Query(value = "select count(*) from tasks where project_id IN (?1)", nativeQuery = true)
	public Long findByList(List<Long> projectids);
	
	@Query(value = "select * from tasks where project_id IN (?1)", nativeQuery = true)
	public List<Tasks> findTasksByList(List<Long> projectids);
	
	@Query(value = "select * from tasks where project_id IN (?1)", nativeQuery = true)
	public List<Tasks> findAllTasksByList(List<Long> projectids);
	
	@Query(value = "select * from tasks where project_id =?1", nativeQuery = true)
	public List<Tasks> findAllTasksByprojectId(Long projectid);
	
	@Query(value = "select * from tasks where project_id IN (?1)", nativeQuery = true)
	public List<Tasks> findByProjects(List<Long> projectids);
	
	@Query(value = "select * from tasks where id= ?1 and status IN ('In Progress','Done')", nativeQuery = true)
	public Tasks findByTaskidAndStatus(Long taskId);

	@Transactional
	@Modifying
	@Query(value = "update tasks set resources = ?3 where project_id =?1 and resources = ?2", nativeQuery = true)
	public void updateResourceByProjectId(Long projectId, String resource, String owner);

	@Transactional
	@Modifying
	@Query(value = "delete from tasks where project_id = ?1", nativeQuery = true)
	public void deleteByProjectId(Long projectId);

	@Query(value = "select * from tasks where task_name = ?1", nativeQuery = true)
	public Tasks findbyTaskName(String taskName);
	
	
	@Query(value = "select * from tasks where project_id = ?1 and id = ?2", nativeQuery = true)
	public List<Tasks> findTaskByProjectIdAndTaskId(Long projectId, Long taskId);
	
	@Query(value = "select count(*) from tasks where project_id = ?1 and resources = ?2 group by resources", nativeQuery = true)
	public Integer resourceTasksCount(Long projectId, Object eachResource);

	@Query(value = "select resource from project_resources where project_id = ?1", nativeQuery = true)
	public List<Object> fetchResourcesByProjectId(Long projectId);

	@Query(value = "select resources from tasks where project_id = ?1 and resources=?2", nativeQuery = true)
	public List<Object> isresourcesPresent(Long projectId, Object eachResource);

	
	@Query(value = "select * from tasks where id = ?1", nativeQuery = true)
	public Tasks getTaskDetailsById(Long id);

}
