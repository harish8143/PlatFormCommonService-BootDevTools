package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "dashboard_list")
public class DashboardList {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "dashboard_name")
	private String dashboardName;

	@Column(name = "created_by", updatable = false)
	private String createdBy;

	@Column(name = "first_name")
	private String firstName;

	@Column(name = "last_name")
	private String lastName;

	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;

	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;

	@Column(name = "default_dashboard")
	private boolean defaultDashboard;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDashboardName() {
		return dashboardName;
	}

	public void setDashboardName(String dashboardName) {
		this.dashboardName = dashboardName;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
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

	public boolean isDefaultDashboard() {
		return defaultDashboard;
	}

	public void setDefaultDashboard(boolean defaultDashboard) {
		this.defaultDashboard = defaultDashboard;
	}

	@Override
	public String toString() {
		return "DashboardList [id=" + id + ", dashboardName=" + dashboardName + ", createdBy=" + createdBy
				+ ", firstName=" + firstName + ", lastName=" + lastName + ", createdTimestamp=" + createdTimestamp
				+ ", lastModifiedTimestamp=" + lastModifiedTimestamp + ", defaultDashboard=" + defaultDashboard + "]";
	}

	public DashboardList(Long id, String dashboardName, String createdBy, String firstName, String lastName,
			LocalDateTime createdTimestamp, LocalDateTime lastModifiedTimestamp, boolean defaultDashboard) {
		super();
		this.id = id;
		this.dashboardName = dashboardName;
		this.createdBy = createdBy;
		this.firstName = firstName;
		this.lastName = lastName;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.defaultDashboard = defaultDashboard;
	}

	public DashboardList() {
		super();
	}
}
