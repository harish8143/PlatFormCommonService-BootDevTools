package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "process_questionnaire")
public class ProcessQuestionnaire {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "question_id")
	private Long questionId;
	
	@Column(name = "program_id")
	private Long programId;
	
	@Column(name = "project_id")
	private Long projectId;
	
	@Column(name = "question")
	private String question;
	
	@Column(name = "created_by")
	private String createdBy;
	
	@Column(name = "created_userid")
	private String createdUserId;
	
	@Column(name = "answer")
	private String answer;
	
	@Column(name = "answered_by")
	private String answeredBy;
	
	@Column(name = "answeredby_userid")
	private String answeredByUserId;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	
	@Column(name = "modified_at")
	private LocalDateTime modifiedAt;
	
	@Column(name = "answered_at")
	private LocalDateTime answeredAt;
	
	public Long getQuestionId() {
		return questionId;
	}

	public void setQuestionId(Long questionId) {
		this.questionId = questionId;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getCreatedUserId() {
		return createdUserId;
	}

	public void setCreatedUserId(String createdUserId) {
		this.createdUserId = createdUserId;
	}

	public String getAnswer() {
		return answer;
	}

	public void setAnswer(String answer) {
		this.answer = answer;
	}

	public String getAnsweredBy() {
		return answeredBy;
	}

	public void setAnsweredBy(String answeredBy) {
		this.answeredBy = answeredBy;
	}

	public String getAnsweredByUserId() {
		return answeredByUserId;
	}

	public void setAnsweredByUserId(String answeredByUserId) {
		this.answeredByUserId = answeredByUserId;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getModifiedAt() {
		return modifiedAt;
	}

	public void setModifiedAt(LocalDateTime modifiedAt) {
		this.modifiedAt = modifiedAt;
	}

	public long getConvertedcreatedAt() {
		return convertedcreatedAt;
	}

	public void setConvertedcreatedAt(long convertedcreatedAt) {
		this.convertedcreatedAt = convertedcreatedAt;
	}

	public long getConvertedmodifiedAt() {
		return convertedmodifiedAt;
	}

	public void setConvertedmodifiedAt(long convertedmodifiedAt) {
		this.convertedmodifiedAt = convertedmodifiedAt;
	}

	@Transient
	public long convertedcreatedAt;
	
	@Transient
	public long convertedansweredAt;
	
	@Transient
	public long convertedmodifiedAt;
	
	@Transient
	private String deleteType;
	
	
	
	public String getDeleteType() {
		return deleteType;
	}

	public void setDeleteType(String deleteType) {
		this.deleteType = deleteType;
	}

	public Long getProgramId() {
		return programId;
	}

	public void setProgramId(Long programId) {
		this.programId = programId;
	}

	public LocalDateTime getAnsweredAt() {
		return answeredAt;
	}

	public void setAnsweredAt(LocalDateTime answeredAt) {
		this.answeredAt = answeredAt;
	}

	public long getConvertedansweredAt() {
		return convertedansweredAt;
	}

	public void setConvertedansweredAt(long convertedansweredAt) {
		this.convertedansweredAt = convertedansweredAt;
	}

}
