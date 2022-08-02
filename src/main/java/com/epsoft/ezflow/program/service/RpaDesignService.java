package com.epsoft.ezflow.program.service;

import java.util.List;

import org.json.simple.JSONObject;

import com.epsoft.ezflow.program.model.RpaDesign;

public interface RpaDesignService {

    JSONObject saveRpaDesign(List<RpaDesign> rpaDesignList);

	JSONObject updateRpaDesign(RpaDesign rpaDesign);

	JSONObject deleteRpaDesign(RpaDesign rpaDesign);

	JSONObject fetchRpaDesign(Long taskId, String timezone);
	
}
