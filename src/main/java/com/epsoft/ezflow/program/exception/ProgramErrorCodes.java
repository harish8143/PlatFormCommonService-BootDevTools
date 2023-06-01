package com.epsoft.ezflow.program.exception;

public enum ProgramErrorCodes {

	INTERNAL_SERVER_ERROR(8001, "Internal server error"),
	PROGRAM_EXISTED(8002, "Program name already exists"),
	PROJECT_EXISTED(8003, "Project name already exists"),
	DATA_NOT_FOUND(8004, "No data found"),
	SQL_EXCEPTION(8005,"Failed to estabilsh connection"),
	RESOURCE_FAILED(8006, "Failed to add the Reources details to the Project"),
	USAGE_LIMITATION(8007,"You have limited access to this product. Please contact EZFlow support team for more details."),
	TASK_EXISTED(8008,"Task name already exists"),
	CATEGORY_EXISTED(8009,"Category name already exists"),
	DASHBOARD_EXISTED(8010, "Dashboard name already exists"),
    MASTERTENANTDELETE_FAILURE(8011,"Tenant Cannot be Deleted as it is a Master Tenant"),
    MASTERTENANTUPDATE_FAILURE(8012,"Tenant Cannot be Updated as it is a Master Tenant"),
    FIELDSUPDATED_SUCCESS(8013,"Record Updated Successfully"),
    FIELDSUPDATED_FAILURE(8014,"Record Not Updated Successfully"),
    FIELDSDELETED_SUCCESS(8015,"Record Deleted Successfully"),
    TENANTDELETED_SUCCESS(8016,"Record Deleted Successfully");
	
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
