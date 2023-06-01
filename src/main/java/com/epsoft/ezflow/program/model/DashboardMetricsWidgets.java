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
@Table(name = "dashboard_metrics_widgets")
public class DashboardMetricsWidgets implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "screen_id")
	private Long screenId;

	@Column(name = "type")
	private String type;

	@Column(name = "child_id")
	private Long childId;

	@Column(name = "widget_type")
	private String widgetType;

	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;

	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	
	@Column(name = "name")
	private String name;
	
	@Column(name = "department")
	private String department;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getScreenId() {
		return screenId;
	}

	public void setScreenId(Long screenId) {
		this.screenId = screenId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getChildId() {
		return childId;
	}

	public void setChildId(Long childId) {
		this.childId = childId;
	}

	public String getWidgetType() {
		return widgetType;
	}

	public void setWidgetType(String widgetType) {
		this.widgetType = widgetType;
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
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	@Override
	public String toString() {
		return "DashboardMetricsWidgets [id=" + id + ", screenId=" + screenId + ", type=" + type + ", childId="
				+ childId + ", widgetType=" + widgetType + ", createdTimestamp=" + createdTimestamp
				+ ", lastModifiedTimestamp=" + lastModifiedTimestamp + ", name=" + name + ", department=" + department
				+ "]";
	}

	public DashboardMetricsWidgets(Long id, Long screenId, String type, Long childId, String widgetType,
			LocalDateTime createdTimestamp, LocalDateTime lastModifiedTimestamp, String name, String department) {
		super();
		this.id = id;
		this.screenId = screenId;
		this.type = type;
		this.childId = childId;
		this.widgetType = widgetType;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.name = name;
		this.department = department;
	}

	public DashboardMetricsWidgets() {
		super();
	}

}
