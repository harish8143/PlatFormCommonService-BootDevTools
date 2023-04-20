package com.epsoft.ezflow.program.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.ProjectDetails;
import com.epsoft.ezflow.program.model.Projects;

@Repository
public interface ProjectsRepository extends JpaRepository<Projects, Long> {

	@Query(value = "select * from projects where LOWER(project_name) = LOWER(?1)", nativeQuery = true)
	public List<Projects> findbyProjectName(String projectName);

	@Query(value = "select * from projects where program_id = ?1", nativeQuery = true)
	public List<Projects> findByProgramId(Long programId);

	@Modifying
	@Transactional
	@Query(value = "delete from projects where id = ?1", nativeQuery = true)
	public void deleteByProjectId(Long id);

	public Projects findProjectById(Long projectId);

	@Query(value = "select * from projects where program_id is null", nativeQuery = true)
	public List<Projects> getUnassignedProjects();

	@Modifying
	@Transactional
	@Query(value = "update projects set program_id = ?1 where id = ?2", nativeQuery = true)
	public void addProjectToProgramById(Long programId, Long Id);

	@Modifying
	@Transactional
	@Query(value = "update projects set resources= ?1 where id = ?2", nativeQuery = true)
	public void addResourceToProjectById(String resources, Long Id);

	@Query(value = "select * from projects where created_by = ?1", nativeQuery = true)
	public List<Projects> findByName(String name);

	@Query(value = "select * from projects p,project_resources r \r\n"
			+ "where p.id=r.project_id and (p.created_by = ?1 or r.resource = ?2 or p.process_owner=?2)", nativeQuery = true)
	public List<Projects> findByNameAndResource(String name, String email);

	@Query(value = "select * from projects p,project_resources r \r\n"
			+ "where p.id=r.project_id and (p.created_by = ?1 or r.resource = ?2 or p.process_owner=?2) and status = ", nativeQuery = true)
	public List<Projects> findByNameAndResourceAndStatus(String name, String email);

	@Query(nativeQuery = true, value = "select * from projects where program_id is null and owner IN (?1)")
	public List<Projects> getUnassignedProjectsByUserInDept(List<String> userids);

	@Query(value = "select  Distinct on (project_name) * from projects p,project_resources r \r\n"
			+ "where p.id=r.project_id and process IN (?3) and (p.created_by = ?1 or r.resource = ?2 or p.process_owner=?2)", nativeQuery = true)
	public List<Projects> findByNameAndResourceAndCategoryAndOwner(String name, String email, List<String> processNames);
	
	@Query(value = "select Distinct on (p.project_name) p.project_name, p.id,p.access, p.initiatives, p.process, p.owner, p.status,p.priority,p.last_modified_by,r.resource,p.map_value_chain,p.measurable_metrics,p.start_date,\r\n" + 
			"p.end_date from projects p,project_resources r\r\n" + 
			"where p.id=r.project_id and process IN (?3) and (p.created_by = ?1 or r.resource = ?2 or p.process_owner=?2)", nativeQuery = true)
	public List<Object> getPrjDetails(String name, String email, List<String> processNames);
	
	@Query(value = "select  Distinct on (project_name) * from projects p,project_resources r \r\n"
			+ "where p.id=r.project_id and process IN (?3) and (p.created_by = ?1 or r.resource = ?2)", nativeQuery = true)
	public List<Projects> findByNameAndResourceAndCategory(String name, String email, List<String> processNames);
	
	@Query(value = "select  Distinct on (project_name) * from projects p,project_resources r \r\n"
			+ "where p.id=r.project_id and process IN (?2) and (r.resource = ?1)", nativeQuery = true)
	public List<Projects> findByResourceAndCategory(String email, List<String> processNames);
	
	@Query(value = "select * from projects where id= ?1 and status IN ('In Progress','Done')", nativeQuery = true)
	public Projects findByProjectIdAndStatus(Long projectId);
	
	@Query(value = "SELECT count(*) FROM projects where created_by =?1", nativeQuery = true)
	public int getCreatedProjectCount(String userName);
	
	@Query(value = "select * from tasks where project_id= ?1 and status IN ('In Progress', 'In review')", nativeQuery = true)
	public List<Integer> findByStatusActive(Long projectId);
	
	@Query(value = "select * from tasks where project_id= ?1 and status = 'Closed'", nativeQuery = true)
	public List<Integer> findByStatusCompleted(Long projectId);
	
	@Query(value = "select * from tasks where project_id= ?1 and current_date>end_date", nativeQuery = true)
	public List<Integer> findByStatusDelayedTask(Long projectId);
	
	@Query(value = "select * FROM files_metadata where project_id= ?1", nativeQuery = true)
	public List<Integer> findByUploadedDocuments(Long projectId);
	
	@Query(value = "select * FROM project_resources where project_id= ?1", nativeQuery = true)
	public List<Integer> findByUsersOnboarded(Long projectId);
	
	@Query(value = "select * FROM project_documents_master where project_id= ?1 and data_type <> 'folder'", nativeQuery = true)
	public List<Integer> findCountByUploadedDocuments(Long projectId);

	@Query(value = "select project_name from projects where id= ?1", nativeQuery = true)
	public String findProjectName(Long projectId);
	
	@Query(value = "select project_name from projects where id= ?1", nativeQuery = true)
	public String fetchProjectName(Long projectId);

	@Query(value = "select * from projects where LOWER(project_name) = LOWER(?1)", nativeQuery = true)
	public List<Projects> fetchByProjectName(String projectName);

	@Query(value = "select * from projects", nativeQuery = true)
	public List<Projects> fectchAllProjects();

	@Query(value = "select count(*) from project_documents_master where project_id= ?1 and data_type = 'folder'", nativeQuery = true)
	public Integer getFoldersCountByProject(Long projectId);
	
	
}
