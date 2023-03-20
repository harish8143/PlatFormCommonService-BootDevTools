package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "project_recent_activities")
public class ProjectRecentActivities {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "project_id")
	private Long projectId;

	@Column(name = "activity",columnDefinition = "text")
	private String activity;
	
	@Column(name = "last_modified_by_email")
	private String lastModifiedByEmail;
	
	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	
	@Column(name = "last_modified_username")
	private String lastModifiedUsername;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getActivity() {
		return activity;
	}

	public void setActivity(String activity) {
		this.activity = activity;
	}

	public String getLastModifiedByEmail() {
		return lastModifiedByEmail;
	}

	public void setLastModifiedByEmail(String lastModifiedByEmail) {
		this.lastModifiedByEmail = lastModifiedByEmail;
	}

	public LocalDateTime getLastModifiedTimestamp() {
		return lastModifiedTimestamp;
	}

	public void setLastModifiedTimestamp(LocalDateTime lastModifiedTimestamp) {
		this.lastModifiedTimestamp = lastModifiedTimestamp;
	}

	public String getLastModifiedUsername() {
		return lastModifiedUsername;
	}

	public void setLastModifiedUsername(String lastModifiedUsername) {
		this.lastModifiedUsername = lastModifiedUsername;
	}

	@Override
	public String toString() {
		return "ProjectRecentActivities [id=" + id + ", projectId=" + projectId + ", activity=" + activity
				+ ", lastModifiedByEmail=" + lastModifiedByEmail + ", lastModifiedTimestamp=" + lastModifiedTimestamp
				+ ", lastModifiedUsername=" + lastModifiedUsername + "]";
	}

	public ProjectRecentActivities(Long id, Long projectId, String activity, String lastModifiedByEmail,
			LocalDateTime lastModifiedTimestamp, String lastModifiedUsername) {
		super();
		this.id = id;
		this.projectId = projectId;
		this.activity = activity;
		this.lastModifiedByEmail = lastModifiedByEmail;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.lastModifiedUsername = lastModifiedUsername;
	}

	public ProjectRecentActivities() {
		super();
	}
}