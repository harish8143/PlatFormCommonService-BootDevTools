package com.epsoft.ezflow.program.model;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "user_category")
public class UserCategory implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_category_seq_generator")
	@SequenceGenerator(name = "user_category_seq_generator",  sequenceName = "user_category_id_seq", allocationSize = 1)
	private Long id;
	private int category_id;
	private String user_id;

	public int getCategory_id() {
		return category_id;
	}

	public void setCategory_id(int category_id) {
		this.category_id = category_id;
	}

	public String getUser_id() {
		return user_id;
	}

	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	@Override
	public String toString() {
		return "UserCategory [category_id=" + category_id + ", user_id=" + user_id + "]";
	}

	public UserCategory(int category_id, String user_id) {
		super();
		this.category_id = category_id;
		this.user_id = user_id;
	}

}
