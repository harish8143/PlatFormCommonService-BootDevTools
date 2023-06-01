package com.epsoft.ezflow.program.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Resources;

@Repository
public interface ResourcesRepository extends JpaRepository<Resources, Long>{

	@Transactional
	@Modifying
	@Query(value = " delete from project_resources where project_id = ?1 and resource = ?2", nativeQuery = true)
	public void deleteResourceByProjectId(Long projectId, String resource);

	@Query(value = " select * from project_resources where project_id = ?1 and resource = ?2", nativeQuery = true)
	public Resources findByProjectId(Long projectId, String resource);
	
	@Query(value = " select * from project_resources where task_id IN (?1)", nativeQuery = true)
	public List<Resources> findByTaskIds(List<Long> taskIds) ;
	
	@Query(value = " select * from project_resources where project_id IN (?1)", nativeQuery = true)
	public List<Resources> findByProjectIds(List<Long> projectIds) ;

	@Query(value = " select * from project_resources where project_id = ?1 ", nativeQuery = true)
	public List<Resources> findByProjectId(Long projectId);

	@Transactional
	@Modifying
	@Query(value = " delete from project_resources where project_id = ?1 ", nativeQuery = true)
	public void deleteByProjectId(Long id);
	
	@Query(value = " select * from project_resources where project_id = ?1 ", nativeQuery = true)
	public List<Resources> findResourcesByProjectId(Long projectId);

	@Query(value = "select count(*) from project_resources where project_id = ?1 ", nativeQuery = true)
	public Integer getResourcesCount(Long projectId);

}
