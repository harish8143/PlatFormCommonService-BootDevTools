package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
import javax.persistence.Transient;

import org.hibernate.annotations.Proxy;

import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "programs")
@Proxy(lazy = false)
public class Programs implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	

	@Column(name = "program_name")
	private String programName;
	
	@Column(name = "program_value_chain")
	private String programValueChain;
	
	@Column(name = "program_health")
	private String programHealth;
	
	@Column(name = "efforts_spent")
	private String effortsSpent;

	private String initiatives;
	private String purpose;
	private String priority;

	@Column(name = "measurable_metrics")
	private String measurableMetrics;

	private String description;

	// @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch =
	// FetchType.EAGER, targetEntity = Projects.class)
	// @JsonIgnore
	// @JoinColumn(name = "program_id", referencedColumnName = "id", nullable =
	// false, updatable = false, insertable = true)
	@OneToMany(cascade = {CascadeType.ALL}, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "program_id", nullable = true)
	@JsonManagedReference
	private List<Projects> project = new ArrayList<Projects>();
	@OneToMany(cascade = {CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "program_id")
	private List<Projects> existingprojects = new ArrayList<Projects>();
	private String access;
	// private Date lastUpdatedDate;
	private String process;
	private String owner;
	private String status;
	@Column(name="created_by", updatable = false)
	private String createdBy;
	@Column(name="last_modified_by")
	private String lastModifiedBy;
	
	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;
	@Column(name="last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	
	@Transient
	private String type;
	
	
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getAccess() {
		return access;
	}

	public void setAccess(String access) {
		this.access = access;
	}

	/*
	 * public Date getLastUpdatedDate() { return lastUpdatedDate; }
	 * 
	 * public void setLastUpdatedDate(Date lastUpdatedDate) { this.lastUpdatedDate =
	 * lastUpdatedDate; }
	 */

	public String getProcess() {
		return process;
	}

	public void setProcess(String process) {
		this.process = process;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}

	

	public List<Projects> getProject() {
		return project;
	}

	public void setProject(List<Projects> project) {
		this.project = project;
	}

	public List<Projects> getExistingprojects() {
		return existingprojects;
	}

	public void setExistingprojects(List<Projects> existingprojects) {
		this.existingprojects = existingprojects;
	}
	
	public String getprogramValueChain() {
		return programValueChain;
	}

	public void setprogramValueChain(String programValueChain) {
		this.programValueChain = programValueChain;
	}

	public String getProgramHealth() {
		return programHealth;
	}

	public void setProgramHealth(String programHealth) {
		this.programHealth = programHealth;
	}

	public String getEffortsSpent() {
		return effortsSpent;
	}

	public void setEffortsSpent(String effortsSpent) {
		this.effortsSpent = effortsSpent;
	}
	
	
	@Override
	public String toString() {
		return "Programs [id=" + id + ", programName=" + programName + ", programValueChain=" + programValueChain
				+ ", programHealth=" + programHealth + ", effortsSpent=" + effortsSpent + ", initiatives=" + initiatives
				+ ", purpose=" + purpose + ", priority=" + priority + ", measurableMetrics=" + measurableMetrics
				+ ", description=" + description + ", project=" + project + ", existingprojects=" + existingprojects
				+ ", access=" + access + ", process=" + process + ", owner=" + owner + ", status=" + status
				+ ", createdBy=" + createdBy + ", lastModifiedBy=" + lastModifiedBy + ", createdTimestamp="
				+ createdTimestamp + ", lastModifiedTimestamp=" + lastModifiedTimestamp + ", type=" + type + "]";
	}

	

	

	public Programs() {
		super();
		// TODO Auto-generated constructor stub
	}

	

	public Programs(Long id, String programName,String programHealth, String effortsSpent, String programValueChain, String initiatives, String purpose, String priority,
			String measurableMetrics, String description, List<Projects> project, List<Projects> existingprojects,
			String access, String process, String owner, String type) {
		super();
		this.id = id;
		this.programName = programName;
		this.initiatives = initiatives;
		this.purpose = purpose;
		this.priority = priority;
		this.measurableMetrics = measurableMetrics;
		this.description = description;
		this.project = project;
		this.existingprojects = existingprojects;
		this.access = access;
		this.process = process;
		this.owner = owner;
		this.type = type;
		this.programValueChain = programValueChain;
		this.programHealth = programHealth;
		this.effortsSpent = effortsSpent;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

}
