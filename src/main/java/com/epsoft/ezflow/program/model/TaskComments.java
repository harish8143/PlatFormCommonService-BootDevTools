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
@Table(name = "task_comments")
public class TaskComments implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "comments", columnDefinition = "text")
	private String comments;
	@Column(name = "task_id")
	private Long taskId;
	@Column(name = "created_by", updatable = false)
	private String createdBy;
	@Column(name = "last_modified_by")
	private String lastModifiedBy;
	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;
	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	@Column(name = "last_modified_user_mail")
	private String lastModifiedUserEmail;
	@Column(name = "created_user_mail")
	private String createdUserEmail;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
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

	public String getLastModifiedUserEmail() {
		return lastModifiedUserEmail;
	}

	public void setLastModifiedUserEmail(String lastModifiedUserEmail) {
		this.lastModifiedUserEmail = lastModifiedUserEmail;
	}

	public String getCreatedUserEmail() {
		return createdUserEmail;
	}

	public void setCreatedUserEmail(String createdUserEmail) {
		this.createdUserEmail = createdUserEmail;
	}

	public TaskComments() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "TaskComments [id=" + id + ", comments=" + comments + ", taskId=" + taskId + ", createdBy=" + createdBy
				+ ", lastModifiedBy=" + lastModifiedBy + ", createdTimestamp=" + createdTimestamp
				+ ", lastModifiedTimestamp=" + lastModifiedTimestamp + ", lastModifiedUserEmail="
				+ lastModifiedUserEmail + ", createdUserEmail=" + createdUserEmail + "]";
	}

	public TaskComments(Long id, String comments, Long taskId, String createdBy, String lastModifiedBy,
			LocalDateTime createdTimestamp, LocalDateTime lastModifiedTimestamp, String lastModifiedUserEmail,
			String createdUserEmail) {
		super();
		this.id = id;
		this.comments = comments;
		this.taskId = taskId;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.lastModifiedUserEmail = lastModifiedUserEmail;
		this.createdUserEmail = createdUserEmail;
	}

}
