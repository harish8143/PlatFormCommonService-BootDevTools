package com.epsoft.ezflow.program.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.ResponseCode;
import com.epsoft.ezflow.program.config.ResponseDto;
import com.epsoft.ezflow.program.model.Category;
import com.epsoft.ezflow.program.service.CategoryService;

import io.swagger.annotations.ApiOperation;

@CrossOrigin
@RestController
@RequestMapping("/platform-service/department")
public class DepartmentController {

	@Autowired
	CategoryService categoryService;

	public static Logger LOGGER = Logger.getLogger(DepartmentController.class);

	@GetMapping("/categories")
	@ApiOperation(value = "To get the list of categories")
	public ResponseEntity<?> getCategoriesList(@RequestHeader("timezone") String timezone) throws Exception {
		LOGGER.info("Start of getCategoriesList");
		List<Category> result = categoryService.getCategoriesDetails(timezone);
		ResponseDto response = new ResponseDto(ResponseCode.SUCCESS.getCode(),
				"Successfully fetched the category details", result);

		LOGGER.info("END of getCategoriesList");
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping("/categories")
	@ApiOperation(value = "To create category")
	public ResponseEntity<?> createCategory(@RequestBody Category category) throws Exception {
		LOGGER.info("Start of createCategory");
		Category result = categoryService.createCategory(category);
		if (result == null) {
			ResponseDto response = new ResponseDto(ResponseCode.SUCCESS.getCode(), "Category already exists", category);
			LOGGER.info("END of createCategory");
			return new ResponseEntity<>(response, HttpStatus.OK);
		} else {
			ResponseDto response = new ResponseDto(ResponseCode.SUCCESS.getCode(), "Successfully created the category",
					result);
			LOGGER.info("END of createCategory");
			return new ResponseEntity<>(response, HttpStatus.OK);

		}
	}

	@PutMapping("/categories")
	@ApiOperation(value = "To update category")
	public ResponseEntity<?> updateCategory(@RequestBody Category category) throws Exception {
		LOGGER.info("Start of updateCategory");
		ResponseDto response = new ResponseDto();
		Category result = categoryService.updateCategory(category);
		if (result == null) {
			response = new ResponseDto(ResponseCode.SUCCESS.getCode(), "Category already exists", category);
			LOGGER.info("END of updateCategory");
			return new ResponseEntity<>(response, HttpStatus.OK);
		} else {
			response = new ResponseDto(ResponseCode.SUCCESS.getCode(), "Successfully updated the category", result);

			LOGGER.info("END of updateCategory");
			return new ResponseEntity<>(response, HttpStatus.OK);

		}
	}

	@DeleteMapping("/categories")
	@ApiOperation(value = "To delete category")
	public ResponseEntity<?> deleteCategory(@RequestBody List<Category> category) throws Exception {
		LOGGER.info("Start of deleteCategory");
		List<Category> result = categoryService.deleteCategory(category);
		ResponseDto response = new ResponseDto(ResponseCode.SUCCESS.getCode(), "Successfully deleted the category",
				result);
		LOGGER.info("END of deleteCategory");
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<?> getCategory(@PathVariable Long id,@RequestHeader("timezone") String timezone) {
		LOGGER.info("Start of gettingCategory");
		Category category = categoryService.findById(id,timezone);
		ResponseDto response = new ResponseDto(ResponseCode.SUCCESS.getCode(),
				"Successfully fetched the category details", category);
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}
	
	@GetMapping("/user")
	public ResponseEntity<?> getCategoryByUser(@RequestHeader("timezone") String timezone){
		List<Long> departmentid = Utils.getDepartments();
		List<Category> category = categoryService.findBydeptId(departmentid,timezone);
		ResponseDto response = new ResponseDto(ResponseCode.SUCCESS.getCode(),
				"Successfully fetched the category details", category);
		return new ResponseEntity<>(response, HttpStatus.OK);
		
	}

}
