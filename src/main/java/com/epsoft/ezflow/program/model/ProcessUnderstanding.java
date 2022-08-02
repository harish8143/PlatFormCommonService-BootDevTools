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
@Table(name = "process_understanding")
public class ProcessUnderstanding {
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "processunderstanding_id")
	private Long processUnderstandingId;
	
	@Column(name = "project_id")
	private Long projectId;
	
	@Column(name = "program_id")
	private Long programId;
	
	@Column(name = "business_challenge")
	private String businessChallenge;
	
	@Column(name = "purpose")
	private String purpose;
	
	@Column(name = "benefits")
	private String benefits;
	
	public String getBenefits() {
		return benefits;
	}

	public void setBenefits(String benefits) {
		this.benefits = benefits;
	}

	@Column(name = "created_by")
	private String createdBy;
	
	@Column(name = "created_userid")
	private String createdUserId;
	
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	
	@Column(name = "modified_at")
	private LocalDateTime modifiedAt;
	
	@Transient
	public long convertedcreatedAt;
	
	@Transient
	public long convertedmodifiedAt;
	
	public Long getProcessUnderstandingId() {
		return processUnderstandingId;
	}

	public void setProcessUnderstandingId(Long processUnderstandingId) {
		this.processUnderstandingId = processUnderstandingId;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getBusinessChallenge() {
		return businessChallenge;
	}

	public void setBusinessChallenge(String businessChallenge) {
		this.businessChallenge = businessChallenge;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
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

	public Long getProgramId() {
		return programId;
	}

	public void setProgramId(Long programId) {
		this.programId = programId;
	}

	

}
