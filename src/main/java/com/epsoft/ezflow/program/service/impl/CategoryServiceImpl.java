package com.epsoft.ezflow.program.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;

import lombok.extern.log4j.Log4j2;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.ResponseCode;
import com.epsoft.ezflow.program.config.ResponseDto;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.model.Category;
import com.epsoft.ezflow.program.model.UserCategory;
import com.epsoft.ezflow.program.repository.CategoryRepository;
import com.epsoft.ezflow.program.repository.UserCategoryRepo;
import com.epsoft.ezflow.program.service.CategoryService;
import com.zaxxer.hikari.HikariDataSource;

@Service
@Log4j2
public class CategoryServiceImpl implements CategoryService {

	@Autowired
	private CategoryRepository categoryRepo;

	@Value("${camunda.authorization}")
	String authorizationUrl;

	@Autowired
	private UserCategoryRepo userCategoryRepo;
	
	@Value("${envusername}")
	String envusername;

	@Value("${envpassword}")
	String envpassword;
	
	@Value("${environment}")
	String environment;

	@Value("${envdb}")
	String envdb;


	@Override
	public List<Category> getCategoriesDetails(String timezone) throws Exception {
		List<Category> categories = categoryRepo.findAllByActive("true");
		categories.forEach(category -> {
			try {
			    if(category.getOwner()== null) {
				category.setOwner(Utils.getUserName());
				}
				category.setCreatedAt(TimezoneConverter.getLocalDateTime(category.getCreatedAt(), timezone));
				category.setModifiedAt(TimezoneConverter.getLocalDateTime(category.getModifiedAt(), timezone));
			} catch (Exception e) {
				log.error("Error occured while parsing time:" + e.getMessage());
				//e.printStackTrace();
			}

		});
		// to get categories in order
		// categories.sort((u1, u2) ->
		// u1.getCategoryId().compareTo(u2.getCategoryId()));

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
		category.setOwner(Utils.getUserName());
		category.setModifiedBy(Utils.getUserName());
		category.setModifiedAt(LocalDateTime.now(ZoneId.of("UTC")));
		Category savedCategory = categoryRepo.save(category);
		// -- Getting master token for the user & user application roles table whereas for schema tables we are using actual tenant id from token.
		String tenantid = Utils.getTenantId();
		String masterTenant = Utils.getMasterTenant();
		
		Executors.newSingleThreadExecutor().execute(new Runnable() {
			@Override
			public void run() {
				try {
					createCamundaDepartmentAuthorizations(category.getCategoryName(), tenantid);
				} catch (Exception e) {
					log.error("Error occured while creating Category "+e.getMessage());
				}

			}
		});
		// ****adding newly created department to existing System Admins***

		// select * from user_application_roles where role = SystemAdmin(wil get list
		// under that tenant then iterate
		// over that list and insert into user_category table )
		try {
			String systemAdminsQuery = "select user_id from user_application_roles where role_id in(select role_id from roles where name='System Admin') and tenant_id = '"
					+ masterTenant + "'";
			JdbcTemplate jdbcTemplate = new JdbcTemplate();
			jdbcTemplate.setDataSource(getDatasoureConfig());
			List<String> adminsList = jdbcTemplate.queryForList(systemAdminsQuery, String.class);
			//checking weather admin list is empty or not
			if(!adminsList.isEmpty()) {
				log.info("SystemAdmins List to link newly created Department: "+ adminsList);
				List<UserCategory> userCategoryList = new ArrayList<UserCategory>();
			for (String sysAdmin : adminsList) {
				log.debug("Iterating through SystemAdmins list to lnik with newly created Department");
				UserCategory userCategory = new UserCategory(category.getCategoryId().intValue(), sysAdmin);
				userCategoryList.add(userCategory);
			}
			userCategoryRepo.saveAll(userCategoryList);
			log.info("Successfully Linked All SystemAdmins with newly created Department");
			}
			}catch (Exception e) {
				// TODO: handle exception
				log.error("Exception occured while linking newly created Department with existing SystemAdmins "+ e.getMessage());
				return savedCategory;
			}

		return savedCategory;

	}

	@Override
	public Category updateCategory(Category category) throws Exception {
		Optional<Category> categoryList = categoryRepo.findById(category.getCategoryId());
		Category existingCategory = categoryList.get();
		if (existingCategory.getCategoryName() != null && existingCategory.getOwner() != null) {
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
			String tenantid = Utils.getTenantId();
			Executors.newSingleThreadExecutor().execute(new Runnable() {
				@Override
				public void run() {
					try {
						deleteCamundaGroup(existingCategory.getCategoryName(), tenantid);
						createCamundaDepartmentAuthorizations(category.getCategoryName(), tenantid);
					} catch (Exception e) {
						log.error("Error occured while updating category::" + e.getMessage());
					}

				}
			});
			Category savedCategory = categoryRepo.save(category);

			return savedCategory;
		} catch (Exception e) {
			log.error("Error occured while updating category::" + e.getMessage());
			return null;
		}

	}

	/*@Override
	public List<Category> deleteCategory(List<Category> categoryList) throws Exception {
		List<Category> list = new ArrayList();
		String defaultDeptName = "Admin";
		Integer deptId = categoryRepo.findByDeptName(defaultDeptName);
		String tenantid = Utils.getTenantId();
		for (Category category : categoryList) {
			try {
				String departmentname = categoryRepo.findCategoryNameByDeptId(category.getCategoryId());
				deleteCamundaGroup(departmentname, tenantid);

			} catch (Exception e) {
				LOGGER.error("Error occured while deleting Category  "+e.getMessage());
			}
			List<String> usersList = categoryRepo.findByDeptId(category.getCategoryId());
			for (String user : usersList) {
				categoryRepo.updateDeptName(deptId, user);
			}

			categoryRepo.deleteById(category.getCategoryId());
			
			/*
			 * Optional<Category> categoryLists =
			 * categoryRepo.findById(category.getCategoryId()); Category existingCategory =
			 * categoryLists.get(); existingCategory.setActive("false");
			 * existingCategory.setCategoryId(category.getCategoryId()); Category
			 * savedCategory = categoryRepo.save(existingCategory); list.add(savedCategory);
			 */
		/*}
		return list;

	}*/
	
	@Override
	public ResponseDto deleteCategory(List<Category> categoryList) throws Exception {

		String tenantid = Utils.getTenantId();
		String defaultDeptName = "Admin";
		Integer defaultDeptId = categoryRepo.findByDeptName(defaultDeptName);
		ResponseDto response = null;
		for (Category category : categoryList) {			
			try {
				String departmentname = categoryRepo.findCategoryNameByDeptId(category.getCategoryId());
				deleteCamundaGroup(departmentname, tenantid);

				List<String> usersList = categoryRepo.findByDeptId(category.getCategoryId());

				categoryRepo.deleteById(category.getCategoryId());
				userCategoryRepo.deleteByCategory(category.getCategoryId());

				// if user has no category after deleting category, we are assigning default
				// category as 'Admin'
				for (String user : usersList) {

					int userDeptCount = userCategoryRepo.getUsercategoryCount(user);

					if (userDeptCount == 0) {

						UserCategory c = new UserCategory(defaultDeptId, user);
						userCategoryRepo.save(c);
					}
				}
				response = new ResponseDto(ResponseCode.SUCCESS.getCode(), "Successfully deleted the category");

			} catch (Exception e) {
				response = new ResponseDto(ResponseCode.FAILURE.getCode(), "Error occured while deleting the category");
				log.error("Error occured while deleting Category : " + e.getMessage());
			}
		}
		return response;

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
			log.error("Error occured while parsing time:" + e.getMessage());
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
				log.error("Error occured while parsing time:" + e.getMessage());
				//e.printStackTrace();
			}

		});
		// to get categories in order
		categories.sort((u1, u2) -> u1.getCategoryId().compareTo(u2.getCategoryId()));

		return categories;
	}

	private void createCamundaDepartmentAuthorizations(String categoryName, String tenantid) throws ParseException {
		// create group
		JSONObject requestObject = new JSONObject();
		String finalgroupName = categoryName.replaceAll("[^a-zA-Z0-9]", "");
		requestObject.put("id", finalgroupName);
		requestObject.put("name", categoryName);
		requestObject.put("type", "WORKFLOW");
		String enginename = tenantid.split("-")[0];
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.add("tenantId", Utils.getTenantId());
		headers.add("asimovservice", "aiotal");
		headers.add("asimovUser", "user");
		HttpEntity<String> entity = new HttpEntity<String>(requestObject.toString(), headers);
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.exchange(authorizationUrl + enginename + "/group/create", HttpMethod.POST, entity, String.class)
				.getBody();

		// create cockpit authorization
		JSONObject requestObject1 = new JSONObject();
		requestObject1.put("resourceType", 0);
		requestObject1.put("type", 1);
		requestObject1.put("resourceId", "cockpit");
		requestObject1.put("groupId", finalgroupName);
		requestObject1.put("permissions", Arrays.asList("ALL"));
		HttpEntity<String> entity1 = new HttpEntity<String>(requestObject1.toString(), headers);
		restTemplate.exchange(authorizationUrl + enginename + "/authorization/create", HttpMethod.POST, entity1,
				String.class);

		// create tasklist authorization
		JSONObject requestObject2 = new JSONObject();
		requestObject2.put("resourceType", 0);
		requestObject2.put("type", 1);
		requestObject2.put("resourceId", "tasklist");
		requestObject2.put("groupId", finalgroupName);
		requestObject2.put("permissions", Arrays.asList("ALL"));
		HttpEntity<String> entity2 = new HttpEntity<String>(requestObject2.toString(), headers);
		restTemplate.exchange(authorizationUrl + enginename + "/authorization/create", HttpMethod.POST, entity2,
				String.class);

		// create process instance authorization
		JSONObject requestObject3 = new JSONObject();
		requestObject3.put("resourceType", 8);
		requestObject3.put("type", 1);
		requestObject3.put("resourceId", "*");
		requestObject3.put("groupId", finalgroupName);
		requestObject3.put("permissions", Arrays.asList("ALL"));
		HttpEntity<String> entity3 = new HttpEntity<String>(requestObject3.toString(), headers);
		restTemplate.exchange(authorizationUrl + enginename + "/authorization/create", HttpMethod.POST, entity3,
				String.class);

		// create filter
		JSONObject requestObject4 = new JSONObject();
		requestObject4.put("name", finalgroupName + "filter");
		requestObject4.put("resourceType", "Task");
		JSONObject internalobject = new JSONObject();
		internalobject.put("description", "filter");
		internalobject.put("priority", 0);
		internalobject.put("color", "#555555");
		internalobject.put("refresh", false);
		internalobject.put("showUndefinedVariable", false);
		requestObject4.put("properties", internalobject);
		requestObject4.put("query", new JSONObject());
		HttpEntity<String> entity4 = new HttpEntity<String>(requestObject4.toString(), headers);
		ResponseEntity<String> response = restTemplate.exchange(authorizationUrl + enginename + "/filter/create",
				HttpMethod.POST, entity4, String.class);
		JSONParser parser = new JSONParser();
		org.json.simple.JSONObject json = (org.json.simple.JSONObject) parser.parse(response.getBody());
		String filterid = json.get("id").toString();

		// create filter authorization
		JSONObject requestObject5 = new JSONObject();
		requestObject5.put("resourceType", 5);
		requestObject5.put("type", 1);
		requestObject5.put("resourceId", filterid);
		requestObject5.put("groupId", finalgroupName);
		requestObject5.put("permissions", Arrays.asList("READ"));
		HttpEntity<String> entity5 = new HttpEntity<String>(requestObject5.toString(), headers);
		restTemplate.exchange(authorizationUrl + enginename + "/authorization/create", HttpMethod.POST, entity5,
				String.class);
	}

	private void deleteCamundaGroup(String categoryName, String tenantid) throws ParseException {

		String enginename = tenantid.split("-")[0];
		String finalgroupName = categoryName.replaceAll("[^a-zA-Z0-9]", "");
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.add("tenantId", Utils.getTenantId());
		headers.add("asimovservice", "aiotal");
		headers.add("asimovUser", "user");
		HttpEntity<String> entity = new HttpEntity<String>(headers);
		RestTemplate restTemplate = new RestTemplate();
		try {
		restTemplate.exchange(authorizationUrl + enginename + "/group/" + finalgroupName,
						HttpMethod.DELETE, entity, String.class).getBody();
		}
		catch(Exception e) {
			e.getMessage();
		}

	}
	public HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + "/" + envdb + "?currentSchema=public"+"&ApplicationName=PCS";
		ds.setJdbcUrl(url);
		ds.setIdleTimeout(6000);
		ds.setDriverClassName("org.postgresql.Driver");
		ds.setIdleTimeout(6000);
		ds.setMaxLifetime(60000);
		ds.setMinimumIdle(0);
		ds.setMaximumPoolSize(1);
		ds.setConnectionTimeout(30000);
		return ds;
	}
}
