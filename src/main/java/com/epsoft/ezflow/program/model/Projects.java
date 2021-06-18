package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="projects")
public class Projects implements Serializable {
	
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
    
   // @Column(name="program_id",insertable =false, updatable=false)
   // private Long programId;
    
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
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
	
    
	
}

