package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.controller.DepartmentController;
import com.epsoft.ezflow.program.model.Category;
import com.epsoft.ezflow.program.repository.CategoryRepository;
import com.epsoft.ezflow.program.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {

	@Autowired
	private CategoryRepository categoryRepo;

	public static Logger LOGGER = Logger.getLogger(CategoryServiceImpl.class);

	@Override
	public List<Category> getCategoriesDetails(String timezone) throws Exception {
		List<Category> categories = categoryRepo.findAllByActive("true");
		categories.forEach(category -> {
			try {
				category.setCreatedAt(TimezoneConverter.getLocalDateTime(category.getCreatedAt(), timezone));
				category.setModifiedAt(TimezoneConverter.getLocalDateTime(category.getModifiedAt(), timezone));
			} catch (Exception e) {
				LOGGER.error("Error occured while parsing time:" + e.getMessage());
				e.printStackTrace();
			}

		});
		// to get categories in order
		//categories.sort((u1, u2) -> u1.getCategoryId().compareTo(u2.getCategoryId()));

		return categories;

	}

	@Override
	public Category createCategory(Category category) throws Exception {
		Category existingCategory = categoryRepo.findByCategoryNameAndActive(category.getCategoryName(), "true");
		if (existingCategory != null)
			return null;
		category.setCreatedAt(LocalDateTime.now(ZoneId.of("UTC")));
		category.setActive("true");
		category.setCreatedBy(Utils.getUserName());
		category.setModifiedBy(Utils.getUserName());
		category.setModifiedAt(LocalDateTime.now(ZoneId.of("UTC")));
		Category savedCategory = categoryRepo.save(category);
		return savedCategory;

	}

	@Override
	public Category updateCategory(Category category) throws Exception {
		Optional<Category> categoryList = categoryRepo.findById(category.getCategoryId());
		Category existingCategory = categoryList.get();
		if(existingCategory.getCategoryName() !=null && existingCategory.getOwner() !=null) {
		if (existingCategory.getCategoryName().equalsIgnoreCase(category.getCategoryName())
				&& existingCategory.getOwner().equalsIgnoreCase(category.getOwner())) {
			return null;
		}
		}
		category.setCreatedBy(Utils.getUserName());
		category.setActive(existingCategory.getActive());
		category.setCreatedAt(existingCategory.getCreatedAt());
		category.setModifiedBy(Utils.getUserName());
		category.setModifiedAt(LocalDateTime.now(ZoneId.of("UTC")));
		try {
			Category savedCategory = categoryRepo.save(category);
			return savedCategory;
		} catch (Exception e) {
			LOGGER.error("Error occured while updating category::" + e.getMessage());
			return null;
		}

	}

	@Override
	public List<Category> deleteCategory(List<Category> categoryList) throws Exception {
		List<Category> list = new ArrayList();
		String defaultDeptName = "Admin";
		for (Category category : categoryList) {
			List<String> usersList = categoryRepo.findByDeptId(category.getCategoryId());
			Integer deptId = categoryRepo.findByDeptName(defaultDeptName);
			for(String user : usersList) {
				categoryRepo.updateDeptName(deptId,user);
			}
			
			categoryRepo.deleteById(category.getCategoryId());
			/*Optional<Category> categoryLists = categoryRepo.findById(category.getCategoryId());
			Category existingCategory = categoryLists.get();
			existingCategory.setActive("false");
			existingCategory.setCategoryId(category.getCategoryId());
			Category savedCategory = categoryRepo.save(existingCategory);
			list.add(savedCategory);*/
		}
		return list;

	}

	@Override
	public Category findById(Long id, String timezone) {
		Optional<Category> category = categoryRepo.findById(id);
		Category existingCategory = category.get();
		try {
			existingCategory.setCreatedAt(TimezoneConverter.getLocalDateTime(category.get().getCreatedAt(), timezone));
			existingCategory
					.setModifiedAt(TimezoneConverter.getLocalDateTime(category.get().getModifiedAt(), timezone));
		} catch (Exception e) {
			LOGGER.error("Error occured while parsing time:" + e.getMessage());
			e.printStackTrace();
		}

		return existingCategory;
	}

	@Override
	public List<Category> findBydeptId(List<Long> departmentid, String timezone) {
		List<Category> categories = categoryRepo.findAllById(departmentid);
		categories.forEach(category -> {
			try {
				category.setCreatedAt(TimezoneConverter.getLocalDateTime(category.getCreatedAt(), timezone));
				category.setModifiedAt(TimezoneConverter.getLocalDateTime(category.getModifiedAt(), timezone));
			} catch (Exception e) {
				LOGGER.error("Error occured while parsing time:" + e.getMessage());
				e.printStackTrace();
			}

		});
		// to get categories in order
		categories.sort((u1, u2) -> u1.getCategoryId().compareTo(u2.getCategoryId()));

		return categories;
	}

}
