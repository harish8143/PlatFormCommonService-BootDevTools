package com.epsoft.ezflow.program.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "initiatives", schema="public")
public class Initiatives {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	
	@Column(name = "initiatives")
	private String initiative;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getInitiative() {
		return initiative;
	}

	public void setInitiative(String initiative) {
		this.initiative = initiative;
	}

	public Initiatives(Long id, String initiative) {
		super();
		this.id = id;
		this.initiative = initiative;
	}

	public Initiatives() {
		super();
		// TODO Auto-generated constructor stub
	}	
}