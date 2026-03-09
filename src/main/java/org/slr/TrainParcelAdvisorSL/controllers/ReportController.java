package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@AllArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/parcels/export")
    public ResponseEntity<byte[]> exportParcelsExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) ParcelStatus status,
            @RequestParam(required = false) String stationCode) {

        ByteArrayOutputStream report = reportService.generateParcelReport(
                startDate, endDate, status, stationCode);

        String filename = "ParcelReport_" + LocalDate.now() + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(report.toByteArray());
    }

    @GetMapping("/analytics")
    public DefaultResponse getAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String stationCode) {
        return DefaultResponse.success(reportService.getAnalyticsData(startDate, endDate, stationCode));
    }
}
