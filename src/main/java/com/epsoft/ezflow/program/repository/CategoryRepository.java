package com.epsoft.ezflow.program.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

	Category findByCategoryName(String categoryName);

	Category findByCategoryNameAndActive(String categoryName, String active);

	@Query(nativeQuery = true, value = "SELECT * FROM category where active = ?1 order by modified_at desc")
	List<Category> findAllByActive(String active);

	@Query(nativeQuery = true, value = "SELECT category_name FROM category where category_id IN (?1)")
	List<String> getCategoryNameById(List<Long> categoryIds);

	@Transactional
	@Modifying
	@Query(nativeQuery = true, value = "update user_category set category_id = ?1 where user_id = ?2")
	public void updateDeptName(Integer categoryId,String user);

	@Query(nativeQuery = true, value = "SELECT category_id FROM category where category_name = ?1 ")
	public Integer findByDeptName(String defaultDeptName);

	@Query(nativeQuery = true, value = "SELECT user_id FROM user_category where category_id = ?1 ")
	List<String> findByDeptId(Long categoryId);
	
	@Query(nativeQuery = true, value = "SELECT category_name FROM category where category_id = ?1 ")
	String findCategoryNameByDeptId(Long categoryId);

	@Query(value = "select * from category",nativeQuery = true)
	List<Category> fetchIdAndNameOfCategory();

	@Query(value = "SELECT category_id FROM category where category_name = ?1",nativeQuery = true)
	public List<Long> fetchDepartmentIdByName(String departmentName);
	
	@Query(value = "SELECT category_name FROM category where category_id IN (?1)",nativeQuery = true)
	public List<String> fetchDepartmentNamesBydepatmentId(List<Long> departmentIdsList);

	@Query(value = "select category_id FROM category where category_name = ?1",nativeQuery = true)
	public String fetchDepartmentId(String department);

	@Query(value = "select category_name from category where category_id = ?1",nativeQuery = true)
	public String fetchDepartmentName(Long departmentId);

}
