package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.model.UserCategory;
@Repository
@Transactional
public interface UserCategoryRepo extends JpaRepository<UserCategory, Long>{

	@Query(nativeQuery = true, value="SELECT DISTINCT(user_id) FROM user_category where category_id IN (?1)")
	List<String> getUsersByCategoryId(List<Long> deptId);


	@Modifying
	@Query(nativeQuery = true, value="DELETE FROM user_category where category_id IN (?1)")
	void deleteByCategory(Long categoryId);


	@Query(nativeQuery = true, value="SELECT count(*) FROM user_category where user_id = ?1")
	int getUsercategoryCount(String user);

	@Query(value="select count(*) from user_category where category_id = ?1", nativeQuery = true)
	Integer findCountOfResourcesBasedOnDepart(Long categoryId);
}
