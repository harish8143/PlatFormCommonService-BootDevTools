package com.epsoft.ezflow.program.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="programs")
public class Programs {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column(name="program_id")
	private Long programId;
    
    @Column(name="program_name")
    private String programName;
    
    private String initiatives;
    private String purpose;
    private String priority;
    
    @Column(name="measurable_metrics")
    private String measurableMetrics;
    
    private String description;

	public Long getProgramId() {
		return programId;
	}

	public void setProgramId(Long programId) {
		this.programId = programId;
	}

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

	@Override
	public String toString() {
		return "Programs [programId=" + programId + ", programName=" + programName + ", initiatives=" + initiatives
				+ ", purpose=" + purpose + ", priority=" + priority + ", measurableMetrics=" + measurableMetrics
				+ ", description=" + description + "]";
	}

	public Programs() {
		super();
	}

	public Programs(Long programId, String programName, String initiatives, String purpose, String priority,
			String measurableMetrics, String description) {
		super();
		this.programId = programId;
		this.programName = programName;
		this.initiatives = initiatives;
		this.purpose = purpose;
		this.priority = priority;
		this.measurableMetrics = measurableMetrics;
		this.description = description;
	}  
}

