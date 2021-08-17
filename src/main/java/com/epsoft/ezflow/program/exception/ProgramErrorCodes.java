package com.epsoft.ezflow.program.exception;

public enum ProgramErrorCodes {

	INTERNAL_SERVER_ERROR(8001, "Internal server error"),
	PROGRAM_EXISTED(8002, "Program name already exists"),
	PROJECT_EXISTED(8003, "Project name already exists"),
	DATA_NOT_FOUND(8004, "No data found"),
	SQL_EXCEPTION(8005,"Failed to estabilsh connection"),
	RESOURCE_FAILED(8006, "Failed to add the Reources details to the Project");
	
	
	
	private final int errorCode;
	private final String errorMsg;

	public int getErrorCode() {
		return errorCode;
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	private ProgramErrorCodes(int errorCode, String errorMsg) {
		this.errorCode = errorCode;
		this.errorMsg = errorMsg;
	}
}
