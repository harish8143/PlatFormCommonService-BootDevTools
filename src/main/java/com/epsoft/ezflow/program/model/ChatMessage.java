package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "chat_message")
public class ChatMessage {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "project_id")
	private int projectId;

	@Column(name = "user_id")
	private String userId;

	@Column(name = "message")
	private String message;

	@Column(name = "rm_id")
	private int rmId;

	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getProjectId() {
		return projectId;
	}

	public void setProjectId(int projectId) {
		this.projectId = projectId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getRmId() {
		return rmId;
	}

	public void setRmId(int rmId) {
		this.rmId = rmId;
	}

	public LocalDateTime getCreatedTimestamp() {
		return createdTimestamp;
	}

	public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
	}

	@Override
	public String toString() {
		return "ChatMessage [id=" + id + ", projectId=" + projectId + ", userId=" + userId + ", message=" + message
				+ ", rmId=" + rmId + ", createdTimestamp=" + createdTimestamp + "]";
	}

	public ChatMessage(Long id, int projectId, String userId, String message, int rmId,
			LocalDateTime createdTimestamp) {
		super();
		this.id = id;
		this.projectId = projectId;
		this.userId = userId;
		this.message = message;
		this.rmId = rmId;
		this.createdTimestamp = createdTimestamp;
	}

	public ChatMessage() {
		super();
	}

}