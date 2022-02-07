package com.epsoft.ezflow.program.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Type;

@Entity
@Table(name = "bpmn_process_info")

public class BpmnProcessInfo extends BaseEntity{

	private static final long serialVersionUID = -1904227811909616933L;

	@Id
	@GeneratedValue(generator = "id_seq",strategy = GenerationType.IDENTITY)
	@Column(name = "id",unique = true,updatable = false,nullable = false)
	public Long id;
	
	@Column(name = "bpmn_model_id",nullable = false)
	public String bpmnModelId;
	
	@Column(name = "process_owner")
	public String processOwner;
	
	@Column(name = "project_owner")
	public String projectOwner;
	
	@Column(name = "active")
	private boolean active;

	@Column(name = "bpmn_Temp_id")
	public Long bpmnTempId;
	
	@Column(name = "bpmn_process_name")
	public String bpmnProcessName;

	@Column(name = "tenant_id")
	public String tenantId;

	@Column(name = "review_comments")
	public String reviewComments;

	@Column(name = "bpmn_process_status")
	public String bpmnProcessStatus;

	@Column(name = "bpmn_process_is_approved")
	public int bpmnProcessApproved;

	@Column(name = "created_by")
	public String userName;
	
	@Column(name = "bpmn_notation_xml")
	@Lob
	@Type(type = "org.hibernate.type.TextType")
	public String bpmnXmlNotation;
	
	@Column(name = "approver_name")
	public String approverName;

	@Column(name = "process_intelligence_id")
	public Long processIntelligenceId;
	
	@Column(name = "category")
	public String category;
	
	@Column(name = "bpmn_conf_process_meta")
	@Lob
	@Type(type = "org.hibernate.type.TextType")
	public String bpmnConfProcessMeta;
	
	@Column(columnDefinition = "boolean default false",name = "has_conformance")
	public boolean hasConformance;
	
	@Column(columnDefinition = "boolean default false", name= "notation_frompi")
	public boolean notationFromPI;
	
	@Transient
	public long convertedCreatedTime;
	
	@Transient
	public long convertedModifiedTime;
	
	public Long getId() {
		return id;
	}

	public String getProcessOwner() {
		return processOwner;
	}

	public void setProcessOwner(String processOwner) {
		this.processOwner = processOwner;
	}

	public String getProjectOwner() {
		return projectOwner;
	}

	public void setProjectOwner(String projectOwner) {
		this.projectOwner = projectOwner;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getBpmnModelId() {
		return bpmnModelId;
	}

	public void setBpmnModelId(String bpmnModelId) {
		this.bpmnModelId = bpmnModelId;
	}

	public Long getBpmnTempId() {
		return bpmnTempId;
	}

	public void setBpmnTempId(Long bpmnTempId) {
		this.bpmnTempId = bpmnTempId;
	}

	public String getBpmnProcessName() {
		return bpmnProcessName;
	}

	public void setBpmnProcessName(String bpmnProcessName) {
		this.bpmnProcessName = bpmnProcessName;
	}

	public String getTenantId() {
		return tenantId;
	}

	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}

	public String getReviewComments() {
		return reviewComments;
	}

	public void setReviewComments(String reviewComments) {
		this.reviewComments = reviewComments;
	}

	public String getBpmnProcessStatus() {
		return bpmnProcessStatus;
	}

	public void setBpmnProcessStatus(String bpmnProcessStatus) {
		this.bpmnProcessStatus = bpmnProcessStatus;
	}

	public int getBpmnProcessApproved() {
		return bpmnProcessApproved;
	}

	public void setBpmnProcessApproved(int bpmnProcessApproved) {
		this.bpmnProcessApproved = bpmnProcessApproved;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getBpmnXmlNotation() {
		return bpmnXmlNotation;
	}

	public void setBpmnXmlNotation(String bpmnXmlNotation) {
		this.bpmnXmlNotation = bpmnXmlNotation;
	}

	public String getApproverName() {
		return approverName;
	}

	public void setApproverName(String approverName) {
		this.approverName = approverName;
	}

	public Long getProcessIntelligenceId() {
		return processIntelligenceId;
	}

	public void setProcessIntelligenceId(Long processIntelligenceId) {
		this.processIntelligenceId = processIntelligenceId;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getBpmnConfProcessMeta() {
		return bpmnConfProcessMeta;
	}

	public void setBpmnConfProcessMeta(String bpmnConfProcessMeta) {
		this.bpmnConfProcessMeta = bpmnConfProcessMeta;
	}

	public boolean isHasConformance() {
		return hasConformance;
	}

	public void setHasConformance(boolean hasConformance) {
		this.hasConformance = hasConformance;
	}

	public boolean isNotationFromPI() {
		return notationFromPI;
	}

	public void setNotationFromPI(boolean notationFromPI) {
		this.notationFromPI = notationFromPI;
	}

	public long getConvertedCreatedTime() {
		return convertedCreatedTime;
	}

	public void setConvertedCreatedTime(long convertedCreatedTime) {
		this.convertedCreatedTime = convertedCreatedTime;
	}

	public long getConvertedModifiedTime() {
		return convertedModifiedTime;
	}

	public void setConvertedModifiedTime(long convertedModifiedTime) {
		this.convertedModifiedTime = convertedModifiedTime;

	}

	@Override
	public String toString() {
		return "BpmnProcessInfo [id=" + id + ", bpmnModelId=" + bpmnModelId + ", bpmnTempId=" + bpmnTempId
				+ ", bpmnProcessName=" + bpmnProcessName + ", tenantId=" + tenantId + ", reviewComments="
				+ reviewComments + ", bpmnProcessStatus=" + bpmnProcessStatus + ", bpmnProcessApproved="
				+ bpmnProcessApproved + ", userName=" + userName + ", bpmnXmlNotation=" + bpmnXmlNotation
				+ ", approverName=" + approverName + ", processIntelligenceId=" + processIntelligenceId + ", category="
				+ category + ", bpmnConfProcessMeta=" + bpmnConfProcessMeta + ", hasConformance=" + hasConformance
				+ ", notationFromPI=" + notationFromPI + ", convertedCreatedTime=" + convertedCreatedTime
				+ ", convertedModifiedTime=" + convertedModifiedTime + "]";
	}
	
	
}
