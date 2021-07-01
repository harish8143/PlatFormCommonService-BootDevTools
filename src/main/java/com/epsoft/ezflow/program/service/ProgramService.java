package com.epsoft.ezflow.program.service;

import java.util.List;
import java.util.Map;
import com.epsoft.ezflow.program.model.Programs;


public interface ProgramService {

	public Map<String, Object> saveProgram(Programs program);

	public List<Programs> fetchAll(String timezone);

}
