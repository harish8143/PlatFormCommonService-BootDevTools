package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "project_resources")
public class Resources implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	private String resource;
	@Column(name = "project_id")
	private Long projectId;
	@Column(name = "task_id")
	private Long taskId;
	@Column(name = "created_by", updatable = false)
	private String createdBy;
	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;
	@Column(name = "last_modified_by")
	private String lastModifiedBy;
	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	private String access;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getResource() {
		return resource;
	}

	public void setResource(String resource) {
		this.resource = resource;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public LocalDateTime getCreatedTimestamp() {
		return createdTimestamp;
	}

	public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
	}

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}

	public String getLastModifiedBy() {
		return lastModifiedBy;
	}

	public void setLastModifiedBy(String lastModifiedBy) {
		this.lastModifiedBy = lastModifiedBy;
	}

	public LocalDateTime getLastModifiedTimestamp() {
		return lastModifiedTimestamp;
	}

	public void setLastModifiedTimestamp(LocalDateTime lastModifiedTimestamp) {
		this.lastModifiedTimestamp = lastModifiedTimestamp;
	}

	public String getAccess() {
		return access;
	}

	public void setAccess(String access) {
		this.access = access;
	}

	@Override
	public String toString() {
		return "Resources [id=" + id + ", resource=" + resource + ", projectId=" + projectId + ", taskId=" + taskId
				+ ", createdBy=" + createdBy + ", createdTimestamp=" + createdTimestamp + ", lastModifiedBy="
				+ lastModifiedBy + ", lastModifiedTimestamp=" + lastModifiedTimestamp + ", access=" + access + "]";
	}

	public Resources() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Resources(Long id, String resource, Long projectId, Long taskId, String createdBy,
			LocalDateTime createdTimestamp, String lastModifiedBy, LocalDateTime lastModifiedTimestamp, String access) {
		super();
		this.id = id;
		this.resource = resource;
		this.projectId = projectId;
		this.taskId = taskId;
		this.createdBy = createdBy;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedBy = lastModifiedBy;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.access = access;
	}

}
