package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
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

}
