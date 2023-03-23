package com.epsoft.ezflow.program.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "dashboard_widgets",schema = "public")
public class DashboardWidgets {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "name")
	private String name;

	@Column(name = "description")
	private String description;
	
	@Column(name = "widget_type")
	private String widgetType;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getWidgetType() {
		return widgetType;
	}

	public void setWidgetType(String widgetType) {
		this.widgetType = widgetType;
	}

	@Override
	public String toString() {
		return "DashboardWidgets [id=" + id + ", name=" + name + ", description=" + description + ", widgetType="
				+ widgetType + "]";
	}

	public DashboardWidgets(Long id, String name, String description, String widgetType) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.widgetType = widgetType;
	}

	public DashboardWidgets() {
		super();
	}

}
