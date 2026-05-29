package com.jobboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateApplicationStatusRequest {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(PENDING|ACCEPTED|REJECTED|WITHDRAWN)$", 
             message = "Status must be PENDING, ACCEPTED, REJECTED, or WITHDRAWN")
    private String status;

    public UpdateApplicationStatusRequest() {
    }

    public UpdateApplicationStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
