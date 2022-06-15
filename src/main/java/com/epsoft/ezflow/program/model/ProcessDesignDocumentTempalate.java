package com.epsoft.ezflow.program.model;

import java.util.List;

import javax.persistence.Transient;

import org.springframework.web.multipart.MultipartFile;

public class ProcessDesignDocumentTempalate {
	
    private String processImage;
	
	private String processName;
	
	private int version;

	private Long projectId;
	
	private String type;
	
	private MultipartFile file;

	public String getProcessImage() {
		return processImage;
	}

	public void setProcessImage(String processImage) {
		this.processImage = processImage;
	}

	public String getProcessName() {
		return processName;
	}

	public void setProcessName(String processName) {
		this.processName = processName;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public MultipartFile getFile() {
		return file;
	}

	public void setFile(MultipartFile file) {
		this.file = file;
	}

}
