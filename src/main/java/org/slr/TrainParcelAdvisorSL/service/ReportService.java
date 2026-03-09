package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.dto.AnalyticsResponse;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

public interface ReportService {
    ByteArrayOutputStream generateParcelReport(
            LocalDate startDate, LocalDate endDate,
            ParcelStatus status, String stationCode);

    AnalyticsResponse getAnalyticsData(
            LocalDate startDate, LocalDate endDate, String stationCode);
}
