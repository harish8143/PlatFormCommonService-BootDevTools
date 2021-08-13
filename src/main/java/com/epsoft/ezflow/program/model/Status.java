package com.epsoft.ezflow.program.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "status")

public class Status {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column(name = "status_id")
	private Long id;
	
	@Column(name = "status_name")
	private String statusName;
	
	@Column(name = "delete_status")
	private Boolean deleteStatus;
	
	
	public Boolean getDeleteStatus() {
		return deleteStatus;
	}
	public void setDeleteStatus(Boolean deleteStatus) {
		this.deleteStatus = deleteStatus;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getStatusName() {
		return statusName;
	}
	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}
	
	public Status() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public Status(Long id, String statusName, Boolean deleteStatus) {
		super();
		this.id = id;
		this.statusName = statusName;
		this.deleteStatus = deleteStatus;
	}
	@Override
	public String toString() {
		return "Status [id=" + id + ", statusName=" + statusName + ", deleteStatus=" + deleteStatus + "]";
	}
	
	
	
	
}
