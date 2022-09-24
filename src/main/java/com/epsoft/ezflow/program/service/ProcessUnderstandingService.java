package com.epsoft.ezflow.program.service;

import org.json.simple.JSONObject;

import com.epsoft.ezflow.program.model.ProcessQuestionnaire;
import com.epsoft.ezflow.program.model.ProcessUnderstanding;

public interface ProcessUnderstandingService {

	JSONObject saveProcessUnderstanding(ProcessUnderstanding processUnderstanding);

	JSONObject updateProcessUnderstanding(ProcessUnderstanding processUnderstanding);

	JSONObject fetchProcessUnderstanding(Long projectId, String timezone);

	

}
