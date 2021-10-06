package com.epsoft.ezflow.program.repository;

import java.time.LocalDateTime;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.TaskComments;

@Repository
public interface TaskCommentsRepository extends JpaRepository<TaskComments, Long> {

	@Query(value = "select * from task_comments where id = ?1 and task_id =?2 ", nativeQuery = true)
	public TaskComments findbyComment(Long id, Long taskId);

	@Transactional
	@Modifying
	@Query(value = "update task_comments set comments =?1, last_modified_by =?2, last_modified_timestamp=?3, last_modified_user_mail =?4 where id =?5", nativeQuery = true)
	public void updateComment(String comments, String userName, LocalDateTime modifiedTimestamp, String userEmail,
			Long id);

	@Transactional
	@Modifying
	@Query(value = "delete from task_comments where task_id = ?1 ", nativeQuery = true)
	public void deleteByTaskId(Long id);

}
