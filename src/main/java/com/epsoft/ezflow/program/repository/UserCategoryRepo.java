package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.UserCategory;
@Repository
public interface UserCategoryRepo extends JpaRepository<UserCategory, Long>{

	@Query(nativeQuery = true, value="SELECT DISTINCT(user_id) FROM user_category where category_id IN (?1)")
	List<String> getUsersByCategoryId(List<Long> deptId);
}
