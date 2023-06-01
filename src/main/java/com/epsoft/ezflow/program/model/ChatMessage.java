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

	@Column(name = "first_name")
	private String firstName;

	@Column(name = "last_name")
	private String lastName;

	@Column(name = "reply_message")
	private String replyMessage;

	@Column(name = "pinned_message")
	private boolean pinnedMessage;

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

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getReplyMessage() {
		return replyMessage;
	}

	public void setReplyMessage(String replyMessage) {
		this.replyMessage = replyMessage;
	}

	public boolean isPinnedMessage() {
		return pinnedMessage;
	}

	public void setPinnedMessage(boolean pinnedMessage) {
		this.pinnedMessage = pinnedMessage;
	}

	@Override
	public String toString() {
		return "ChatMessage [id=" + id + ", projectId=" + projectId + ", userId=" + userId + ", message=" + message
				+ ", rmId=" + rmId + ", createdTimestamp=" + createdTimestamp + ", firstName=" + firstName
				+ ", lastName=" + lastName + ", replyMessage=" + replyMessage + ", pinnedMessage=" + pinnedMessage
				+ "]";
	}

	public ChatMessage(Long id, int projectId, String userId, String message, int rmId, LocalDateTime createdTimestamp,
			String firstName, String lastName, String replyMessage, boolean pinnedMessage) {
		super();
		this.id = id;
		this.projectId = projectId;
		this.userId = userId;
		this.message = message;
		this.rmId = rmId;
		this.createdTimestamp = createdTimestamp;
		this.firstName = firstName;
		this.lastName = lastName;
		this.replyMessage = replyMessage;
		this.pinnedMessage = pinnedMessage;
	}

	public ChatMessage() {
		super();
	}

}
