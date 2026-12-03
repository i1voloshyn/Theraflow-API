package dev.ivanvoloshyn.theraflowapi.exception.exceptions;

import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;

public class AppointmentException extends TheraflowApiException {
    public AppointmentException(ErrorCode code) {
        super(code);
    }
}
