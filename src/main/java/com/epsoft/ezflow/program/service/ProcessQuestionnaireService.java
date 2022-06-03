package com.epsoft.ezflow.program.service;

import org.json.simple.JSONObject;

import com.epsoft.ezflow.program.model.ProcessQuestionnaire;

public interface ProcessQuestionnaireService {

	JSONObject saveProcessQuestionnaire(ProcessQuestionnaire processQuestionnaire);

	JSONObject updateProcessQuestionnaire(ProcessQuestionnaire processQuestionnaire);

	JSONObject fetchProcessQuestionnaire(Long projectId, String timezone);

	JSONObject deleteProcessQuestionnaire(Long questionId,String deleteType);

}
