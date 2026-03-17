package com.populace.dto.response;

import java.util.List;

public record BulkUploadResponse(
    int totalRows,
    int successCount,
    int failureCount,
    List<BulkUploadRowResult> results
) {
    public record BulkUploadRowResult(
        int rowNumber,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        boolean success,
        String message
    ) {}
}
