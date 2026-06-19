package com.example.advanced.dto;

/** Downloadable payroll file payload returned to the controller. */
public record PayrollDownload(
        byte[] content,
        String filename,
        String contentType
) {
}
