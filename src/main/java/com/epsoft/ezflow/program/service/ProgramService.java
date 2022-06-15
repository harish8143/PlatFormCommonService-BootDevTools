package com.epsoft.ezflow.program.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.json.simple.JSONObject;

import com.epsoft.ezflow.program.model.ProcessDesignDocument;
import com.epsoft.ezflow.program.model.ProcessDesignDocumentTempalate;
import com.epsoft.ezflow.program.model.Programs;


public interface ProgramService {

	public Map<String, Object> saveProgram(Programs program);

	public List<Programs> fetchAll(String timezone);

	public Map<String, Object> exportProject(Long projectId, String timezone) throws IOException;
	
	public int verifyUserRoleToCreateNewProgram();

	Map<String, Object> exportProcessDesignDocument(ProcessDesignDocument request, String timezone) throws IOException, InvalidFormatException;

	public Map<String, Object> exportPDDwithTemplate(ProcessDesignDocumentTempalate processDesignDocumentTempalate);

}
