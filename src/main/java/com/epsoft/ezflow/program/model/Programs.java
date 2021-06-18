package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

@Entity
@Table(name="programs")
public class Programs implements Serializable  {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
    
    @Column(name="program_name")
    private String programName;
    
    private String initiatives;
    private String purpose;
    private String priority;
    
    @Column(name="measurable_metrics")
    private String measurableMetrics;
    
    private String description;
    
	/*
	 * @LazyCollection(LazyCollectionOption.FALSE)
	 * 
	 * @OneToMany(cascade = CascadeType.ALL)
	 * 
	 * @JoinColumn(name = "program_id", nullable = false)
	 */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, targetEntity = Projects.class)
	@JoinColumn(name = "program_id", referencedColumnName = "id", nullable = false, updatable = false, insertable = true)
	@org.hibernate.annotations.Cascade(value = org.hibernate.annotations.CascadeType.ALL)
    private List<Projects> project;

	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	public String getInitiatives() {
		return initiatives;
	}

	public void setInitiatives(String initiatives) {
		this.initiatives = initiatives;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<Projects> getProject() {
		return project;
	}

	public void setProject(List<Projects> project) {
		this.project = project;
	}
    
    
    
    

	
	
}

