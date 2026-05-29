package com.jobboard.dto.request;

import jakarta.validation.constraints.NotBlank;

public class ApplyJobRequest {

    @NotBlank
    private String coverLetter;

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
}
