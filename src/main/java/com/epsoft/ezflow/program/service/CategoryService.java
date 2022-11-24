package com.epsoft.ezflow.program.service;

import java.util.List;

import com.epsoft.ezflow.program.config.ResponseDto;
import com.epsoft.ezflow.program.model.Category;

public interface CategoryService {

	List<Category> getCategoriesDetails(String timezone) throws Exception;

	Category createCategory(Category category) throws Exception;

	Category updateCategory(Category category) throws Exception;

	ResponseDto deleteCategory(List<Category> category) throws Exception;

	Category findById(Long id,String timezone);

	List<Category> findBydeptId(List<Long> departmentid, String timezone);

}
