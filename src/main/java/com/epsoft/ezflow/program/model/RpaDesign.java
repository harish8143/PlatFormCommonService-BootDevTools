package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "rpa_design")
public class RpaDesign {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "program_id")
	private Long programId;
	
	@Column(name = "project_id")
	private Long projectId;
	
	@Column(name = "task_id")
	private Long taskId;
	
	@Column(name = "step_no")
	private int stepNo;
	
	@Column(name = "steps")
	private String steps;
	
	@Column(name = "description")
	private String description;
	
	@Column(name = "configuration")
	private String configuration;
	
	@Column(name = "created_by")
	private String createdBy;
	
	@Column(name = "created_userid")
	private String createdUserId;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	
	@Column(name = "modified_at")
	private LocalDateTime modifiedAt;
	
	@Transient
	public long convertedcreatedAt;
	
	@Transient
	public long convertedmodifiedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getProgramId() {
		return programId;
	}

	public void setProgramId(Long programId) {
		this.programId = programId;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}

	public int getStepNo() {
		return stepNo;
	}

	public void setStepNo(int stepNo) {
		this.stepNo = stepNo;
	}

	public String getSteps() {
		return steps;
	}

	public void setSteps(String steps) {
		this.steps = steps;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getConfiguration() {
		return configuration;
	}

	public void setConfiguration(String configuration) {
		this.configuration = configuration;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getCreatedUserId() {
		return createdUserId;
	}

	public void setCreatedUserId(String createdUserId) {
		this.createdUserId = createdUserId;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getModifiedAt() {
		return modifiedAt;
	}

	public void setModifiedAt(LocalDateTime modifiedAt) {
		this.modifiedAt = modifiedAt;
	}

	public long getConvertedcreatedAt() {
		return convertedcreatedAt;
	}

	public void setConvertedcreatedAt(long convertedcreatedAt) {
		this.convertedcreatedAt = convertedcreatedAt;
	}

	public long getConvertedmodifiedAt() {
		return convertedmodifiedAt;
	}

	public void setConvertedmodifiedAt(long convertedmodifiedAt) {
		this.convertedmodifiedAt = convertedmodifiedAt;
	}
	
	

}
