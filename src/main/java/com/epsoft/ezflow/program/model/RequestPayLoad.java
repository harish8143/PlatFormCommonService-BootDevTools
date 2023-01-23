package com.epsoft.ezflow.program.model;

import java.util.LinkedHashMap;
import java.util.List;

public class RequestPayLoad {
	private List<LinkedHashMap<String,Object>> list;

	public List<LinkedHashMap<String,Object>> getObjects() {
		return list;
	}

	public void setObjects(List<LinkedHashMap<String,Object>> list) {
		this.list = list;
	}
	
	

}
