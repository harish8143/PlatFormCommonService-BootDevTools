package com.epsoft.ezflow.program.model;

public class ProcessDesignDocument {
	
	private String asisprocessImage;
	
	private String tobeprocessImage;
	
	private String asisprocessName;
	
	private String tobeprocessName;
	
	private int version;

	private Long projectId;
	
	private String type;
	

	public String getAsisprocessName() {
		return asisprocessName;
	}

	public void setAsisprocessName(String asisprocessName) {
		this.asisprocessName = asisprocessName;
	}

	public String getTobeprocessName() {
		return tobeprocessName;
	}

	public void setTobeprocessName(String tobeprocessName) {
		this.tobeprocessName = tobeprocessName;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public String getAsisprocessImage() {
		return asisprocessImage;
	}

	public void setAsisprocessImage(String asisprocessImage) {
		this.asisprocessImage = asisprocessImage;
	}

	public String getTobeprocessImage() {
		return tobeprocessImage;
	}

	public void setTobeprocessImage(String tobeprocessImage) {
		this.tobeprocessImage = tobeprocessImage;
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

	

	

}
