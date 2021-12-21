package com.epsoft.ezflow.program.model;



public class TaskProgress {
	private String name;
	private Integer value;
	
	
	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public Integer getValue() {
		return value;
	}


	public void setValue(Integer value) {
		this.value = value;
	}


	public TaskProgress(String name, Integer value) {
		super();
		this.name = name;
		this.value = value;
	}

}
