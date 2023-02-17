package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "task_categories")
public class TaskCategory implements Serializable{
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	@Column(name = "category")
	private String category;
	@Column(name = "created_by", updatable = false)
	private String createdBy;
	@Column(name = "last_modified_by")
	private String lastModifiedBy;
	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;
	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	@Column(name = "email_id")
	private String emailId;
	
	@Transient
	private String display;
	
	public String getDisplay() {
		return display;
	}

	public void setDisplay(String display) {
		this.display = display;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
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
	
	
	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public TaskCategory() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	@Override
	public String toString() {
		return "TaskCategory [id=" + id + ", category=" + category + ", createdBy=" + createdBy + ", lastModifiedBy="
				+ lastModifiedBy + ", createdTimestamp=" + createdTimestamp + ", lastModifiedTimestamp="
				+ lastModifiedTimestamp + ", emailId=" + emailId + "]";
	}

	public TaskCategory(Long id, String category, String createdBy, String lastModifiedBy,
			LocalDateTime createdTimestamp, LocalDateTime lastModifiedTimestamp, String emailId) {
		super();
		this.id = id;
		this.category = category;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.emailId = emailId;
	}

	
	

}
