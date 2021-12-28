package com.epsoft.ezflow.program.model;



public class TaskProgress {
	private Long id;
    private String name;
	private Integer value;
	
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


	public Integer getValue() {
		return value;
	}


	public void setValue(Integer value) {
		this.value = value;
	}


	public TaskProgress(Long id,String name, Integer value) {
		super();
		this.id = id;
		this.name = name;
		this.value = value;
	}

}
