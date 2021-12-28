package com.epsoft.ezflow.program.model;

import java.util.Date;

public class TaskDueDate {

	private String taskName;
	private Date endDate;
	
	public TaskDueDate(String taskName, Date endDate) {
		super();
		this.taskName = taskName;
		this.endDate = endDate;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public Date getEndDate() {
		return endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}
	
	
}
