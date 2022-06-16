package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.FilesMetaData;

@Repository
public interface FilesMetaDataRepository extends JpaRepository<FilesMetaData, Long>{
	
	
    @Query(value = "select * from files_metadata where project_id = ?1 and status='ACCEPTED'", nativeQuery = true)
    public List<FilesMetaData> findPaged(Pageable sortedByDateDesc,Long projectId);	
	

    @Query(value = "select * from files_metadata where project_id = ?1", nativeQuery = true)
	public List<FilesMetaData> findByProjectId(Long projectId);

	@Query(value = "select * from files_metadata where project_id = ?1 and task_id =?2", nativeQuery = true)
	public List<FilesMetaData> findByProjectIdAndTaskId(Long projectId, Long taskId);

	@Query(value = "select category from files_metadata where project_id = ?1", nativeQuery = true)
	public List<String> findTaskCategoryByproject(Long projectId);


}
