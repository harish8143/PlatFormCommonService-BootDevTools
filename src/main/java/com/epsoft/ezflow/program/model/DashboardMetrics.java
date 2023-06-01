package com.epsoft.ezflow.program.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "dashboard_metrics", schema = "public")
public class DashboardMetrics implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "name")
	private String name;

	@Column(name = "description")
	private String description;
	
	@Column(name = "metric_icon")
	private String metricIcon;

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

	public String getMetricIcon() {
		return metricIcon;
	}

	public void setMetricIcon(String metricIcon) {
		this.metricIcon = metricIcon;
	}

	@Override
	public String toString() {
		return "DashboardMetrics [id=" + id + ", name=" + name + ", description=" + description + ", metricIcon="
				+ metricIcon + "]";
	}
	
	public DashboardMetrics(Long id, String name, String description, String metricIcon) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.metricIcon = metricIcon;
	}

	public DashboardMetrics() {
		super();

	}

}
