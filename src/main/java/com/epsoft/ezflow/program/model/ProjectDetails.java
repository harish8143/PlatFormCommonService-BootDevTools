package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.epsoft.ezflow.program.config.StringToListConverter;
import com.fasterxml.jackson.annotation.JsonBackReference;
public class ProjectDetails implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;

	private String projectName;

	private Integer projectPercentage;

	private String projectHealth;

	private String initiatives;

	private List<String> resources = new ArrayList<String>();
	private String owner;

	private String startDate;

	private String endDate;

	private String priority;

	private String processOwner;

	private String measurableMetrics;

	private String mapValueChain;

	private String process;
	private String description;
	private String type;
	private String access;
	private String status;

	private String effortsSpent;

	private String programHealth;

	private String programPurpose;

	public String getProcessOwner() {
		return processOwner;
	}

	public void setProcessOwner(String processOwner) {
		this.processOwner = processOwner;
	}

	public String getProgramPurpose() {
		return programPurpose;
	}

	public void setProgramPurpose(String programPurpose) {
		this.programPurpose = programPurpose;
	}

	@Transient
	private String programName;

	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	private String programValueChain;

	private String createdBy;
	private String lastModifiedBy;

	private LocalDateTime createdTimestamp;
	private LocalDateTime lastModifiedTimestamp;

	private String resource;

	private String projectPurpose;

	public String getProjectPurpose() {
		return projectPurpose;
	}

	public void setProjectPurpose(String projectPurpose) {
		this.projectPurpose = projectPurpose;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getInitiatives() {
		return initiatives;
	}

	public void setInitiatives(String initiatives) {
		this.initiatives = initiatives;
	}

	public List<String> getResources() {
		return resources;
	}

	public void setResources(List<String> resources) {
		this.resources = resources;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public String getMeasurableMetrics() {
		return measurableMetrics;
	}

	public void setMeasurableMetrics(String measurableMetrics) {
		this.measurableMetrics = measurableMetrics;
	}

	public String getMapValueChain() {
		return mapValueChain;
	}

	public void setMapValueChain(String mapValueChain) {
		this.mapValueChain = mapValueChain;
	}

	public String getProcess() {
		return process;
	}

	public void setProcess(String process) {
		this.process = process;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getAccess() {
		return access;
	}

	public void setAccess(String access) {
		this.access = access;
	}


	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getLastModifiedBy() {
		return lastModifiedBy;
	}

	public void setLastModifiedBy(String lastModifiedBy) {
		this.lastModifiedBy = lastModifiedBy;
	}

	public LocalDateTime getCreatedTimestamp() {
		return createdTimestamp;
	}

	public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
	}

	public LocalDateTime getLastModifiedTimestamp() {
		return lastModifiedTimestamp;
	}

	public void setLastModifiedTimestamp(LocalDateTime lastModifiedTimestamp) {
		this.lastModifiedTimestamp = lastModifiedTimestamp;
	}


	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String getProjectHealth() {
		return projectHealth;
	}

	public void setProjectHealth(String projectHealth) {
		this.projectHealth = projectHealth;
	}

	public Integer getProjectPercentage() {
		return projectPercentage;
	}

	public void setProjectPercentage(Integer projectPercentage) {
		this.projectPercentage = projectPercentage;
	}

	public String getProgramValueChain() {
		return programValueChain;
	}

	public void setProgramValueChain(String programValueChain) {
		this.programValueChain = programValueChain;
	}

	public String getEffortsSpent() {
		return effortsSpent;
	}

	public void setEffortsSpent(String effortsSpent) {
		this.effortsSpent = effortsSpent;
	}

	public String getProgramHealth() {
		return programHealth;
	}

	public void setProgramHealth(String programHealth) {
		this.programHealth = programHealth;
	}

	public String getResource() {
		return resource;
	}

	public void setResource(String resource) {
		this.resource = resource;
	}

	public ProjectDetails() {
		super();
	}

	@Override
	public String toString() {
		return "Projects [id=" + id + ", projectName=" + projectName + ", projectPercentage=" + projectPercentage
				+ ", projectHealth=" + projectHealth + ", initiatives=" + initiatives + ", resources=" + resources
				+ ", owner=" + owner + ", startDate=" + startDate + ", endDate=" + endDate + ", priority=" + priority
				+ ", processOwner=" + processOwner + ", measurableMetrics=" + measurableMetrics + ", mapValueChain="
				+ mapValueChain + ", process=" + process + ", description=" + description + ", type=" + type
				+ ", access=" + access + ", status=" + status + ", effortsSpent=" + effortsSpent + ", programHealth="
				+ programHealth + ", programPurpose=" + programPurpose + ", programName=" + programName
				+ ", programValueChain=" + programValueChain + ", createdBy=" + createdBy + ", lastModifiedBy="
				+ lastModifiedBy + ", createdTimestamp=" + createdTimestamp + ", lastModifiedTimestamp="
				+ lastModifiedTimestamp +  ", resource=" + resource
				+ ", projectPurpose=" + projectPurpose + "]";
	}

	public ProjectDetails(Long id, String projectName, Integer projectPercentage, String projectHealth, String initiatives,
			List<String> resources, String owner, String startDate, String endDate, String priority, String processOwner,
			String measurableMetrics, String mapValueChain, String process, String description, String type,
			String access, String status, String effortsSpent, String programHealth, String programPurpose,
			String programName, String programValueChain, String createdBy, String lastModifiedBy,
			LocalDateTime createdTimestamp, LocalDateTime lastModifiedTimestamp, Programs program, List<Tasks> tasks,
			List<Resources> resource, String projectPurpose) {
		super();
		this.id = id;
		this.projectName = projectName;
		this.projectPercentage = projectPercentage;
		this.projectHealth = projectHealth;
		this.initiatives = initiatives;
		this.resources = resources;
		this.owner = owner;
		this.startDate = startDate;
		this.endDate = endDate;
		this.priority = priority;
		this.processOwner = processOwner;
		this.measurableMetrics = measurableMetrics;
		this.mapValueChain = mapValueChain;
		this.process = process;
		this.description = description;
		this.type = type;
		this.access = access;
		this.status = status;
		this.effortsSpent = effortsSpent;
		this.programHealth = programHealth;
		this.programPurpose = programPurpose;
		this.programName = programName;
		this.programValueChain = programValueChain;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.projectPurpose = projectPurpose;
	}

}
