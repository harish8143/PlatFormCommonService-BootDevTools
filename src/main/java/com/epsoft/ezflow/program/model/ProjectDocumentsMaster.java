package com.epsoft.ezflow.program.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

@Entity
@Table(name = "project_documents_master")
public class ProjectDocumentsMaster {
		
		@Id
		@GeneratedValue(strategy = GenerationType.SEQUENCE)
		private Long id;
		@Column(name = "project_id")
		private Long projectId; 
		@Column(name = "label")
		private String label;
		@Column(name = "file_size")
		private Long fileSize;
		@Column(name = "uploaded_date")
		private LocalDateTime uploadedDate;
		@Column(name = "uploaded_by")
		private String uploadedBy;
		@Column(name = "task_id")
		private Long taskId;
		@Column(name = "key")
		private String key;
		@Column(name = "data_type")
		private String dataType;
		@Column(name = "child_id")
		private Long childId;
		
		@Transient
		private List<MultipartFile> filePath;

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

		public String getLabel() {
			return label;
		}

		public void setLabel(String label) {
			this.label = label;
		}

		public Long getFileSize() {
			return fileSize;
		}

		public void setFileSize(Long fileSize) {
			this.fileSize = fileSize;
		}

		public LocalDateTime getUploadedDate() {
			return uploadedDate;
		}

		public void setUploadedDate(LocalDateTime uploadedDate) {
			this.uploadedDate = uploadedDate;
		}

		public String getUploadedBy() {
			return uploadedBy;
		}

		public void setUploadedBy(String uploadedBy) {
			this.uploadedBy = uploadedBy;
		}

		public Long getTaskId() {
			return taskId;
		}

		public void setTaskId(Long taskId) {
			this.taskId = taskId;
		}

		public String getKey() {
			return key;
		}

		public void setKey(String key) {
			this.key = key;
		}

		public String getDataType() {
			return dataType;
		}

		public void setDataType(String dataType) {
			this.dataType = dataType;
		}

		public Long getChildId() {
			return childId;
		}

		public void setChildId(Long childId) {
			this.childId = childId;
		}

		public List<MultipartFile> getFilePath() {
			return filePath;
		}

		public void setFilePath(List<MultipartFile> filePath) {
			this.filePath = filePath;
		}
		
		@Override
		public String toString() {
			return "ProjectDocumentsMaster [id=" + id + ", projectId=" + projectId + ", label=" + label + ", fileSize="
					+ fileSize + ", uploadedDate=" + uploadedDate + ", uploadedBy=" + uploadedBy + ", taskId=" + taskId
					+ ", key=" + key + ", childId=" + childId + ", dataType=" + dataType + ", filePath=" + filePath + "]";
		}
		
		public ProjectDocumentsMaster(Long id, Long projectId, String label, Long fileSize, LocalDateTime uploadedDate,
				String uploadedBy, Long taskId, Long childId, String key, String dataType, List<MultipartFile> filePath) {
			super();
			this.id = id;
			this.projectId = projectId;
			this.label = label;
			this.fileSize = fileSize;
			this.uploadedDate = uploadedDate;
			this.uploadedBy = uploadedBy;
			this.taskId = taskId;
			this.key = key;
			this.dataType = dataType;
			this.childId = childId;
			this.filePath = filePath;
		}
		
		public ProjectDocumentsMaster() {
			super();
			// TODO Auto-generated constructor stub
		}
		
		@Transient
		List<FileDetails> fileDetails;

		public List<FileDetails> getFileDetails() {
			return fileDetails;
		}

		public void setFileDetails(List<FileDetails> fileDetails) {
			this.fileDetails = fileDetails;
		}

		public class FileDetails {
			private Long childId;
			private String key;
			private String dataType;
			private Long taskId;

			public Long getChildId() {
				return childId;
			}

			public void setChildId(Long childId) {
				this.childId = childId;
			}

			public String getKey() {
				return key;
			}

			public void setKey(String key) {
				this.key = key;
			}

			public String getDataType() {
				return dataType;
			}

			public void setDataType(String dataType) {
				this.dataType = dataType;
			}

			public Long getTaskId() {
				return taskId;
			}

			public void setTaskId(Long taskId) {
				this.taskId = taskId;
			}
		}

	}
