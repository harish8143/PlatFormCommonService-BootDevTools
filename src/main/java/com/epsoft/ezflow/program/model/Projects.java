package com.epsoft.ezflow.program.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="projects")
public class Projects {
	
    @Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column(name="project_id")
	private Long projectId;
    
    @Column(name="project_name")
    private String projectName;
    
    private String initiatives;
    private String resources;
    private String owner;
    
    @Column(name="start_date")
    private Date startDate;
    
    @Column(name="end_date")
    private Date endDate;
    
    private String priority;
    
    @Column(name="measurable_metrics")
    private String measurableMetrics;
    
    @Column(name="map_value_chain")
    private String mapValueChain;
    
    private String process;
    private String description;
	public Long getProjectId() {
		return projectId;
	}
	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}
	public String getProjectName() {
		return projectName;
	}
	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}
	public String getInitiatives() {
		return initiatives;
	}
	public void setInitiatives(String initiatives) {
		this.initiatives = initiatives;
	}
	public String getResources() {
		return resources;
	}
	public void setResources(String resources) {
		this.resources = resources;
	}
	public String getOwner() {
		return owner;
	}
	public void setOwner(String owner) {
		this.owner = owner;
	}
	public Date getStartDate() {
		return startDate;
	}
	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}
	public Date getEndDate() {
		return endDate;
	}
	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public String getMeasurableMetrics() {
		return measurableMetrics;
	}
	public void setMeasurableMetrics(String measurableMetrics) {
		this.measurableMetrics = measurableMetrics;
	}
	public String getMapValueChain() {
		return mapValueChain;
	}
	public void setMapValueChain(String mapValueChain) {
		this.mapValueChain = mapValueChain;
	}
	public String getProcess() {
		return process;
	}
	public void setProcess(String process) {
		this.process = process;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	@Override
	public String toString() {
		return "Projects [projectId=" + projectId + ", projectName=" + projectName + ", initiatives=" + initiatives
				+ ", resources=" + resources + ", owner=" + owner + ", startDate=" + startDate + ", endDate=" + endDate
				+ ", priority=" + priority + ", measurableMetrics=" + measurableMetrics + ", mapValueChain="
				+ mapValueChain + ", process=" + process + ", description=" + description + "]";
	}
	public Projects() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Projects(Long projectId, String projectName, String initiatives, String resources, String owner,
			Date startDate, Date endDate, String priority, String measurableMetrics, String mapValueChain,
			String process, String description) {
		super();
		this.projectId = projectId;
		this.projectName = projectName;
		this.initiatives = initiatives;
		this.resources = resources;
		this.owner = owner;
		this.startDate = startDate;
		this.endDate = endDate;
		this.priority = priority;
		this.measurableMetrics = measurableMetrics;
		this.mapValueChain = mapValueChain;
		this.process = process;
		this.description = description;
	}
   
}

