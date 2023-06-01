package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.ProjectDocumentsMaster;

public interface ProjectDocumentsMasterRepo extends JpaRepository<ProjectDocumentsMaster, Long> {
	
	@Query(value = "select * from project_documents_master where project_id = ?1 order by id ASC", nativeQuery = true)
	public List<ProjectDocumentsMaster> findByProjectId(Long projectId);
	
	@Query(value = "select * from project_documents_master where project_id = ?1 and task_id =?2", nativeQuery = true)
	public List<ProjectDocumentsMaster> findByProjectIdAndTaskId(Long projectId, Long taskId);

	@Query(value = "select label from project_documents_master where id=?1", nativeQuery = true)
	public String findLabelNameId(Long ids);
	
	@Query(value = "select * from project_documents_master where id=?1", nativeQuery = true)
	public ProjectDocumentsMaster getDataBasedOnId(Long ids);

	@Transactional
	@Modifying
	@Query(value = "delete from project_documents_master where project_id = ?1", nativeQuery = true)
	public void deleteByProjectId(Long projectId);

	
	@Query(value = "select * from project_documents_master where id=?1", nativeQuery = true)
	public ProjectDocumentsMaster fetchFolderOrFileData(Object eachFileOrFoldersids);
	
}