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
import com.epsoft.ezflow.program.model.ProcessQuestionnaire;
import com.epsoft.ezflow.program.repository.ProcessQuestionnaireRepo;
import com.epsoft.ezflow.program.service.ProcessQuestionnaireService;

import lombok.extern.log4j.Log4j2;

@Service
@Configuration
@Log4j2
@RefreshScope
public class ProcessQuestionnaireServiceImpl implements ProcessQuestionnaireService {
	
	@Autowired
	ProcessQuestionnaireRepo processQuestionnaireRepo;

	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject saveProcessQuestionnaire(ProcessQuestionnaire processQuestionnaire) {
		
		JSONObject result = new JSONObject();
		ProcessQuestionnaire process = new ProcessQuestionnaire();
		process.setQuestion(processQuestionnaire.getQuestion());
		process.setProgramId(processQuestionnaire.getProgramId());
		process.setCreatedBy(processQuestionnaire.getCreatedBy());
		process.setAnswer(processQuestionnaire.getAnswer());
		process.setAnsweredBy(processQuestionnaire.getAnsweredBy());
		process.setProjectId(processQuestionnaire.getProjectId());
		process.setCreatedUserId(processQuestionnaire.getCreatedUserId());
		process.setAnsweredByUserId(processQuestionnaire.getAnsweredByUserId());
		process.setCreatedAt(LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")));
		processQuestionnaireRepo.save(process);
		result.put("message", "ProcessQuestionnaire created successfully");
		result.put("data", null);
		return result;
	}

	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject updateProcessQuestionnaire(ProcessQuestionnaire processQuestionnaire) {
		JSONObject result = new JSONObject();
		if(processQuestionnaire.getAnswer()!=null)
		{
		processQuestionnaireRepo.updatewithanswer(processQuestionnaire.getAnswer(), 
				processQuestionnaire.getAnsweredBy(), processQuestionnaire.getAnsweredByUserId(), LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")), LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")), processQuestionnaire.getQuestionId());
		}else {
		processQuestionnaireRepo.updatewithquestion(processQuestionnaire.getQuestion(),
					processQuestionnaire.getCreatedBy(), processQuestionnaire.getCreatedUserId(), LocalDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")), processQuestionnaire.getQuestionId());
		}
		result.put("message", "ProcessQuestionnaire updated successfully");
		result.put("data", null);
		return result;
	}

	@Override
	public JSONObject fetchProcessQuestionnaire(Long projectId, String timezone) {
		JSONObject result = new JSONObject();
		List<ProcessQuestionnaire> list = processQuestionnaireRepo.findByProjectId(projectId);
		list.stream().forEach(x->{
			try {
				x.setConvertedcreatedAt(TimezoneConverter.getLong(x.getCreatedAt(), timezone));
				if(null != x.getModifiedAt())
				{
					x.setConvertedmodifiedAt(TimezoneConverter.getLong(x.getModifiedAt(), timezone));
				}else {
					x.setConvertedmodifiedAt(TimezoneConverter.getLong(x.getCreatedAt(), timezone));
				}
				
				if(null != x.getAnsweredAt())
				{
					x.setConvertedansweredAt(TimezoneConverter.getLong(x.getAnsweredAt(), timezone));
				}else {
					x.setConvertedansweredAt(TimezoneConverter.getLong(x.getCreatedAt(), timezone));
				}
			} catch (Exception e) {
				log.info(e.getMessage());
			}
		});
		result.put("message", "ProcessQuestionnaire fetched successfully");
		result.put("data", list);
		return result;
	}

	@Override
	@Transactional(transactionManager = "tenantTransactionManager")
	public JSONObject deleteProcessQuestionnaire(Long questionId,String deleteType) {
		JSONObject result = new JSONObject();
		if(deleteType.equalsIgnoreCase("answer"))
		{
		processQuestionnaireRepo.deleteAnswerByQuestionId(questionId,"");
		}else if(deleteType.equalsIgnoreCase("question"))
		{
			processQuestionnaireRepo.deleteByQuestionId(questionId);
		}
		result.put("message", "ProcessQuestionnaire deleted successfully");
		result.put("data", null);
		return result;
	}

}
