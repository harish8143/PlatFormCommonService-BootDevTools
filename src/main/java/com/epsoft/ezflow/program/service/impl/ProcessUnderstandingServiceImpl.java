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


import com.epsoft.ezflow.program.model.ProcessUnderstanding;
import com.epsoft.ezflow.program.repository.ProcessUnderstandingRepo;
import com.epsoft.ezflow.program.service.ProcessUnderstandingService;

import lombok.extern.log4j.Log4j2;

@Service
@Configuration
@Log4j2
@RefreshScope
public class ProcessUnderstandingServiceImpl implements ProcessUnderstandingService  {

	@Autowired
	ProcessUnderstandingRepo processUnderstandingRepo;
	
	
	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject saveProcessUnderstanding(ProcessUnderstanding processUnderstanding) {
		
		JSONObject result = new JSONObject();
		ProcessUnderstanding process = new ProcessUnderstanding();
		process.setBusinessChallenge(processUnderstanding.getBusinessChallenge());
		process.setCreatedBy(processUnderstanding.getCreatedBy());
		process.setProgramId(processUnderstanding.getProgramId());
		process.setProjectId(processUnderstanding.getProjectId());
		process.setPurpose(processUnderstanding.getPurpose());
		process.setBenefits(processUnderstanding.getBenefits());
		process.setCreatedUserId(processUnderstanding.getCreatedUserId());
		process.setCreatedAt(LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")));
		processUnderstandingRepo.save(process);
		result.put("message", "ProcessUnderstanding created successfully");
		result.put("data", null);
		return result;
	}


	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject updateProcessUnderstanding(ProcessUnderstanding processUnderstanding) {
		JSONObject result = new JSONObject();
		processUnderstandingRepo.update(processUnderstanding.getBusinessChallenge(),processUnderstanding.getPurpose(),processUnderstanding.getBenefits(),LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")), processUnderstanding.getProcessUnderstandingId()); 
		result.put("message", "ProcessUnderstanding updated successfully");
		result.put("data", null);
		return result;
	}


	@Override
	public JSONObject fetchProcessUnderstanding(Long projectId, String timezone) {
		JSONObject result = new JSONObject();
		List<ProcessUnderstanding> list = processUnderstandingRepo.findByProjectId(projectId); 
		list.stream().forEach(x->{
			try {
				x.setConvertedcreatedAt(TimezoneConverter.getLong(x.getCreatedAt(), timezone));
				if(null != x.getModifiedAt())
				{
					x.setConvertedmodifiedAt(TimezoneConverter.getLong(x.getModifiedAt(), timezone));
				}
			} catch (Exception e) {
				log.info(e.getMessage());
			}
			
		});
		result.put("message", "ProcessUnderstanding fetched successfully");
		result.put("data", list);
		return result;
	}
	
	

}
