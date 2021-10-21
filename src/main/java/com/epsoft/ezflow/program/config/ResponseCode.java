package com.epsoft.ezflow.program.config;

public enum ResponseCode {
	
	SUCCESS(4200),
	NOT_FOUND(4404),
	INTERNAL_ERROR(4500),
	FAILURE(4500),
	BAD_REQUEST(4400);

	private final Integer code;

	ResponseCode(Integer code) {
		this.code = code;
	}

	public Integer getCode() {
		return code;
	}


}
