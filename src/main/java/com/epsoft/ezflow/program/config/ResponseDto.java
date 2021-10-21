package com.epsoft.ezflow.program.config;

public class ResponseDto {

	private Integer status;
	private String message;
	private Object data;

	public ResponseDto(Integer status, String message, Object data) {
		this.status = status;
		this.message = message;
		this.data = data;
	}

	public ResponseDto(Integer status, String message) {
		this.status = status;
		this.message = message;
	}

	public ResponseDto() {
		
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

}
