package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long>{

	Category findByCategoryName(String categoryName);

	Category findByCategoryNameAndActive(String categoryName, String active);
	
	List<Category> findAllByActive(String active);

}
