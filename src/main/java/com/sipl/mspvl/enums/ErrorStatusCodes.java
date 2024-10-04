package com.sipl.mspvl.enums;

public enum ErrorStatusCodes {
    NONE(0, "None"), VALIDATION_ERROR(101, "Validation Error"), DATA_UPDATE_FAILED(203, "Data Update Failed"), DATA_INSERTION_FAILED(202, "Data Insertion Failed"), UNIQUE_KEY_ERROR(409, "Unique Key Error"), NOT_FOUND(404, "Unknown Error"), UNKNOWN_ERROR(500, "Unknown Error"), DATA_ALREADY_EXIST(301, "Data already exist"),SERVICE_NOT_AVIALABLE(503,"Api Not reachable");

    private final int statusCode;
    private final String statusMessage;

    ErrorStatusCodes(int statusCode, String statusMessage) {
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

}
