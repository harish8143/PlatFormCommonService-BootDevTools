package com.epsoft.ezflow.program.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.TaskHistory;
import com.epsoft.ezflow.program.model.Tasks;
@Repository
public interface TaskHistoryRepo extends JpaRepository<TaskHistory, Long> {

	@Transactional
	@Modifying
	@Query(value = "delete from task_history where task_id = ?1", nativeQuery = true)
	public void deleteByTaskId(Long id);
	
	@Query(value = "select * from task_history where task_id IN (?1)", nativeQuery = true)
	public List<TaskHistory> findAllTasksHistoryByTaskId(List<Long> taskIds);

}
