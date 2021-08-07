package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.springframework.web.multipart.MultipartFile;

@Entity
@Table(name = "files_metadata")
public class FilesMetaData {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	private String category;
	@Column(name="file_name")
	private String fileName;
	@Column(name="uploaded_date")
    private LocalDateTime uploadedDate;
	@Column(name="uploaded_by")
    private String uploadedBy;
	@Column(name="file_size")
    private Long fileSize;
    private String comments;
    @Transient
    private List<MultipartFile> filePath;
    @Column(name="project_id")
    private Long projectId;
    @Column(name="request_to")
    private String requestTo;
    @Column(name="request_from")
    private String requestFrom;
    private String status;
    @Column(name="task_id")
    private Long taskId;
    
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public LocalDateTime getUploadedDate() {
		return uploadedDate;
	}
	public void setUploadedDate(LocalDateTime date) {
		this.uploadedDate = date;
	}
	public String getUploadedBy() {
		return uploadedBy;
	}
	public void setUploadedBy(String uploadedBy) {
		this.uploadedBy = uploadedBy;
	}
	public Long getFileSize() {
		return fileSize;
	}
	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	public List<MultipartFile> getFilePath() {
		return filePath;
	}
	public void setFilePath(List<MultipartFile> filePath) {
		this.filePath = filePath;
	}
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getProjectId() {
		return projectId;
	}
	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}
	public String getRequestTo() {
		return requestTo;
	}
	public void setRequestTo(String requestTo) {
		this.requestTo = requestTo;
	}
	public String getRequestFrom() {
		return requestFrom;
	}
	public void setRequestFrom(String requestFrom) {
		this.requestFrom = requestFrom;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	
	public Long getTaskId() {
		return taskId;
	}
	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}
	
	@Override
	public String toString() {
		return "FilesMetaData [id=" + id + ", category=" + category + ", fileName=" + fileName + ", uploadedDate="
				+ uploadedDate + ", uploadedBy=" + uploadedBy + ", fileSize=" + fileSize + ", comments=" + comments
				+ ", filePath=" + filePath + ", projectId=" + projectId + ", requestTo=" + requestTo + ", requestFrom="
				+ requestFrom + ", status=" + status + ", taskId=" + taskId + "]";
	}
	public FilesMetaData() {
		super();
	}
	public FilesMetaData(Long id, String category, String fileName, LocalDateTime uploadedDate, String uploadedBy, Long fileSize,
			String comments, List<MultipartFile> filePath, Long projectId, String requestTo, String requestFrom, String status,
			Long taskId) {
		super();
		this.id = id;
		this.category = category;
		this.fileName = fileName;
		this.uploadedDate = uploadedDate;
		this.uploadedBy = uploadedBy;
		this.fileSize = fileSize;
		this.comments = comments;
		this.filePath = filePath;
		this.projectId = projectId;
		this.requestTo = requestTo;
		this.requestFrom = requestFrom;
		this.status = status;
		this.taskId = taskId;
	}
	
    
}
