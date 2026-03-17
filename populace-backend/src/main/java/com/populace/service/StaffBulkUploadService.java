package com.populace.service;

import com.populace.dto.request.RoleAssignmentRequest;
import com.populace.dto.request.StaffCreateRequest;
import com.populace.dto.response.BulkUploadResponse;
import com.populace.repository.RoleRepository;
import com.populace.repository.SiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;

@RequiredArgsConstructor
@Service
public class StaffBulkUploadService {

    private final StaffService staffService;
    private final RoleRepository roleRepository;
    private final SiteRepository siteRepository;

    public BulkUploadResponse bulkUpload(Long businessId, MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        if (filename != null && filename.endsWith(".csv")) return processCsv(businessId, file);
        throw new IllegalArgumentException("Only CSV files are supported");
    }

    private BulkUploadResponse processCsv(Long businessId, MultipartFile file) throws IOException {
        List<BulkUploadResponse.BulkUploadRowResult> results = new ArrayList<>();
        int successCount = 0, failureCount = 0, rowNum = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (rowNum == 0) { rowNum++; continue; }
                if (line.trim().isEmpty()) { rowNum++; continue; }

                String[] cols = line.split(",");
                String employeeCode = cols.length > 0 ? cols[0].trim() : "";
                String firstName    = cols.length > 1 ? cols[1].trim() : "";
                String lastName     = cols.length > 2 ? cols[2].trim() : "";
                String email        = cols.length > 3 ? cols[3].trim() : "";

                try {
                    StaffCreateRequest request = parseCsvRow(cols, businessId);
                    var created = staffService.createStaff(businessId, request);
                    String competenceLevel = cols.length > 19 ? cols[19].trim() : null;
                    if (competenceLevel != null && !competenceLevel.isEmpty()) {
                        staffService.updateCompetenceLevels(businessId, created.id(),
                            List.of(competenceLevel.toUpperCase()));
                    }
                    successCount++;
                    results.add(new BulkUploadResponse.BulkUploadRowResult(rowNum, employeeCode, firstName, lastName, email, true, "Success"));
                } catch (Exception e) {
                    failureCount++;
                    results.add(new BulkUploadResponse.BulkUploadRowResult(rowNum, employeeCode, firstName, lastName, email, false, e.getMessage()));
                }
                rowNum++;
            }
        }
        return new BulkUploadResponse(successCount + failureCount, successCount, failureCount, results);
    }

    private StaffCreateRequest parseCsvRow(String[] cols, Long businessId) {
        String employeeCode   = cols.length > 0 ? cols[0].trim() : "";
        String firstName      = cols.length > 1 ? cols[1].trim() : "";
        String lastName       = cols.length > 2 ? cols[2].trim() : "";
        String email          = cols.length > 3 ? cols[3].trim() : "";
        String phone          = cols.length > 4 ? cols[4].trim() : "";
        String employmentType = cols.length > 5 ? cols[5].trim() : "permanent";
        String roleNames      = cols.length > 6 ? cols[6].trim() : "";
        String siteNames      = cols.length > 7 ? cols[7].trim() : "";
        Integer minHpd  = cols.length > 8  ? parseInteger(cols[8])  : null;
        Integer maxHpd  = cols.length > 9  ? parseInteger(cols[9])  : null;
        Integer minHpw  = cols.length > 10 ? parseInteger(cols[10]) : null;
        Integer maxHpw  = cols.length > 11 ? parseInteger(cols[11]) : null;
        Integer minHpm  = cols.length > 12 ? parseInteger(cols[12]) : null;
        Integer maxHpm  = cols.length > 13 ? parseInteger(cols[13]) : null;
        Integer minDoff = cols.length > 14 ? parseInteger(cols[14]) : null;
        Integer maxSpd  = cols.length > 15 ? parseInteger(cols[15]) : null;
        String compType = cols.length > 16 ? cols[16].trim() : "hourly";
        Double hourly   = cols.length > 17 ? parseDouble(cols[17]) : null;
        Double monthly  = cols.length > 18 ? parseDouble(cols[18]) : null;
        String compLevel = cols.length > 19 ? cols[19].trim() : "L2";

        List<Long> roleIds = resolveRoleIdsByName(businessId, roleNames);
        List<Long> siteIds = resolveSiteIdsByName(businessId, siteNames);
        List<RoleAssignmentRequest> roleRequests = roleIds.stream()
            .map(id -> new RoleAssignmentRequest(id, compLevel)).toList();

        return new StaffCreateRequest(firstName, lastName, email, phone, employeeCode,
            employmentType, roleRequests, siteIds,
            minHpd, maxHpd, minHpw, maxHpw, minHpm, maxHpm, minDoff, maxSpd,
            compType, hourly, monthly);
    }

    private List<Long> resolveRoleIdsByName(Long businessId, String roleNames) {
        if (roleNames == null || roleNames.isEmpty()) return List.of();
        List<Long> ids = new ArrayList<>();
        for (String name : roleNames.split(";")) {
            String t = name.trim();
            roleRepository.findByBusiness_IdAndDeletedAtIsNull(businessId).stream()
                .filter(r -> r.getName().equalsIgnoreCase(t)).findFirst().ifPresent(r -> ids.add(r.getId()));
        }
        return ids;
    }

    private List<Long> resolveSiteIdsByName(Long businessId, String siteNames) {
        if (siteNames == null || siteNames.isEmpty()) return List.of();
        List<Long> ids = new ArrayList<>();
        for (String name : siteNames.split(";")) {
            String t = name.trim();
            siteRepository.findByBusiness_IdAndDeletedAtIsNull(businessId).stream()
                .filter(s -> s.getName().equalsIgnoreCase(t)).findFirst().ifPresent(s -> ids.add(s.getId()));
        }
        return ids;
    }

    private Integer parseInteger(String v) {
        if (v == null || v.trim().isEmpty()) return null;
        try { return Integer.parseInt(v.trim()); } catch (Exception e) { return null; }
    }

    private Double parseDouble(String v) {
        if (v == null || v.trim().isEmpty()) return null;
        try { return Double.parseDouble(v.trim()); } catch (Exception e) { return null; }
    }

    public byte[] generateCsvTemplate() {
        return ("employee_code,first_name,last_name,email,phone,employment_type,roles,sites," +
            "min_hours_per_day,max_hours_per_day,min_hours_per_week,max_hours_per_week," +
            "min_hours_per_month,max_hours_per_month,min_days_off_per_week,max_sites_per_day," +
            "compensation_type,hourly_rate,monthly_rate,competence_level\r\n").getBytes();
    }
}
