package com.epsoft.ezflow.program.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.model.RpaDesign;
import com.epsoft.ezflow.program.repository.RpaDesignRepo;
import com.epsoft.ezflow.program.service.RpaDesignService;

import lombok.extern.log4j.Log4j2;

@Service
@Configuration
@Log4j2
@RefreshScope
public class RpaDesignServiceImpl implements RpaDesignService {
	
	@Autowired
	RpaDesignRepo rpaDesignRepo;
	
	
	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject saveRpaDesign(List<RpaDesign> rpaDesignList) {
		JSONObject result = new JSONObject();
		rpaDesignList.stream().forEach(rpaDesign->{
			  
			  RpaDesign response = new RpaDesign();
			  response.setProgramId(rpaDesign.getProgramId());
			  response.setProjectId(rpaDesign.getProjectId());
			  response.setTaskId(rpaDesign.getTaskId());
			  response.setStepNo(rpaDesign.getStepNo());
			  response.setSteps(rpaDesign.getSteps());
			  response.setConfiguration(rpaDesign.getConfiguration());
			  response.setDescription(rpaDesign.getDescription());
			  response.setCreatedBy(rpaDesign.getCreatedBy());
			  response.setCreatedUserId(rpaDesign.getCreatedUserId());
			  response.setCreatedAt(LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")));
			  rpaDesignRepo.save(response);
		});
	  
		result.put("message", "RpaDesign created successfully");
		result.put("data", null);
		return result;
	}


	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject updateRpaDesign(RpaDesign rpaDesign) {
		JSONObject result = new JSONObject();
		rpaDesignRepo.update(rpaDesign.getSteps(), rpaDesign.getDescription(), rpaDesign.getConfiguration(), 
		     LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")), rpaDesign.getId());
		result.put("message", "RpaDesign updated successfully");
		result.put("data", null);
		return result;
	}


	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject deleteRpaDesign(RpaDesign rpaDesign) {
		JSONObject result = new JSONObject();
		rpaDesignRepo.deleteById(rpaDesign.getId());
		result.put("message", "RpaDesign deleted successfully");
		result.put("data", null);
		return result;
	}


	@Override
	public JSONObject fetchRpaDesign(Long taskId,String timezone) {
		JSONObject result = new JSONObject();
		List<RpaDesign> response = rpaDesignRepo.findByTaskId(taskId);
		int i=1;
	     for(RpaDesign x: response ){
			try {
				
				x.setStepNo(i);
				x.setConvertedcreatedAt(TimezoneConverter.getLong(x.getCreatedAt(), timezone));
				if(null != x.getModifiedAt())
				{
					x.setConvertedmodifiedAt(TimezoneConverter.getLong(x.getModifiedAt(), timezone));
				}else {
					x.setConvertedmodifiedAt(TimezoneConverter.getLong(x.getCreatedAt(), timezone));
				}
			    i++;

			} catch (Exception e) {
				log.info(e.getMessage());
			}
			
		};
		result.put("message", "RpaDesign fetched successfully");
		result.put("data", response);
		return result;
	}
	
	

}
