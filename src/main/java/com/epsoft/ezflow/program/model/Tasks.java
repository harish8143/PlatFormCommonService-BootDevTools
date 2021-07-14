package com.epsoft.ezflow.program.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.epsoft.ezflow.program.config.CustomSequenceGenerator;
import com.epsoft.ezflow.program.config.StringToListConverter;

@Entity
@Table(name = "tasks")
public class Tasks implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tasks_sequence")
	@GenericGenerator(name = "passwords_seq", strategy = "com.epsoft.ezflow.program.config.CustomSequenceGenerator", parameters = @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"))
	private Long id;
	@Column(name = "task_category")
	private String taskCategory;
	@Column(name = "task_name")
	private String taskName;
	private String priority;
	@Column(name = "time_estimate")
	private int timeEstimate;
	@Column(name = "start_date")
	private Date startDate;
	@Column(name = "end_date")
	private Date endDate;
	@Column(name = "resources",columnDefinition = "text")
	@Convert(converter = StringToListConverter.class)
	private List<String> resources = new ArrayList<String>();
	@Column(name = "approvers",columnDefinition = "text")
	@Convert(converter = StringToListConverter.class)
	private List<String> approvers = new ArrayList<String>();
	private String status;
	private String description;
	@Column(name = "created_by", updatable = false)
	private String createdBy;
	@Column(name = "last_modified_by")
	private String lastModifiedBy;
	@Column(name = "created_timestamp", updatable = false)
	private LocalDateTime createdTimestamp;
	@Column(name = "last_modified_timestamp")
	private LocalDateTime lastModifiedTimestamp;
	@Column(name = "project_id")
	private Long projectId;
	@Transient
	private String percentageComplete;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTaskCategory() {
		return taskCategory;
	}

	public void setTaskCategory(String taskCategory) {
		this.taskCategory = taskCategory;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public int getTimeEstimate() {
		return timeEstimate;
	}

	public void setTimeEstimate(int timeEstimate) {
		this.timeEstimate = timeEstimate;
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

	public List<String> getResources() {
		return resources;
	}

	public void setResources(List<String> resources) {
		this.resources = resources;
	}

	public List<String> getApprovers() {
		return approvers;
	}

	public void setApprovers(List<String> approvers) {
		this.approvers = approvers;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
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

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getPercentageComplete() {
		return percentageComplete;
	}

	public void setPercentageComplete(String percentageComplete) {
		this.percentageComplete = percentageComplete;
	}

	public Tasks() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "Tasks [id=" + id + ", taskCategory=" + taskCategory + ", taskName=" + taskName + ", priority="
				+ priority + ", timeEstimate=" + timeEstimate + ", startDate=" + startDate + ", endDate=" + endDate
				+ ", resources=" + resources + ", approvers=" + approvers + ", status=" + status + ", description="
				+ description + ", createdBy=" + createdBy + ", lastModifiedBy=" + lastModifiedBy
				+ ", createdTimestamp=" + createdTimestamp + ", lastModifiedTimestamp=" + lastModifiedTimestamp
				+ ", projectId=" + projectId + ", percentageComplete=" + percentageComplete + "]";
	}

	public Tasks(Long id, String taskCategory, String taskName, String priority, int timeEstimate, Date startDate,
			Date endDate, List<String> resources, List<String> approvers, String status, String description, String createdBy,
			String lastModifiedBy, LocalDateTime createdTimestamp, LocalDateTime lastModifiedTimestamp, Long projectId,
			String percentageComplete) {
		super();
		this.id = id;
		this.taskCategory = taskCategory;
		this.taskName = taskName;
		this.priority = priority;
		this.timeEstimate = timeEstimate;
		this.startDate = startDate;
		this.endDate = endDate;
		this.resources = resources;
		this.approvers = approvers;
		this.status = status;
		this.description = description;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.createdTimestamp = createdTimestamp;
		this.lastModifiedTimestamp = lastModifiedTimestamp;
		this.projectId = projectId;
		this.percentageComplete = percentageComplete;
	}

}
