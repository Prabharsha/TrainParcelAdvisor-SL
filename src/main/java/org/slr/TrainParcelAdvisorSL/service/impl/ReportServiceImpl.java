package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slr.TrainParcelAdvisorSL.dto.AnalyticsResponse;
import org.slr.TrainParcelAdvisorSL.entities.Destination;
import org.slr.TrainParcelAdvisorSL.entities.Parcel;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.repository.DestinationRepository;
import org.slr.TrainParcelAdvisorSL.repository.ParcelRepository;
import org.slr.TrainParcelAdvisorSL.service.ReportService;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ParcelRepository parcelRepository;
    private final DestinationRepository destinationRepository;

    @Override
    public ByteArrayOutputStream generateParcelReport(
            LocalDate startDate, LocalDate endDate,
            ParcelStatus status, String stationCode) {

        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.of(2020, 1, 1).atStartOfDay();
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<Parcel> parcels = parcelRepository.findParcelsForReport(start, end, status, stationCode);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            createParcelDetailsSheet(workbook, parcels);
            createSummarySheet(workbook, parcels, start, end);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos;
        } catch (Exception e) {
            log.error("Error generating report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate report", e);
        }
    }

    @Override
    public AnalyticsResponse getAnalyticsData(LocalDate startDate, LocalDate endDate, String stationCode) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<Parcel> parcels = parcelRepository.findParcelsForReport(start, end, null, stationCode);

        // Summary stats
        BigDecimal totalRevenue = parcels.stream()
                .map(p -> p.getTotalCharge() != null ? BigDecimal.valueOf(p.getTotalCharge()) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double avgWeight = parcels.stream()
                .filter(p -> p.getWeightInKg() != null)
                .mapToDouble(Parcel::getWeightInKg)
                .average().orElse(0.0);

        long deliveredCount = parcels.stream().filter(p -> p.getStatus() == ParcelStatus.DELIVERED).count();
        long pendingCount = parcels.stream().filter(p -> p.getStatus() == ParcelStatus.PENDING).count();
        long inTransitCount = parcels.stream().filter(p -> p.getStatus() == ParcelStatus.IN_TRANSIT).count();

        AnalyticsResponse.SummaryStats summary = AnalyticsResponse.SummaryStats.builder()
                .totalParcels(parcels.size())
                .totalRevenue(totalRevenue.setScale(2, RoundingMode.HALF_UP))
                .avgWeight(Math.round(avgWeight * 100.0) / 100.0)
                .deliveredCount(deliveredCount)
                .pendingCount(pendingCount)
                .inTransitCount(inTransitCount)
                .build();

        // Daily trends
        Map<LocalDate, List<Parcel>> byDate = parcels.stream()
                .filter(p -> p.getCreatedDateTime() != null)
                .collect(Collectors.groupingBy(p -> p.getCreatedDateTime().toLocalDate(),
                        TreeMap::new, Collectors.toList()));

        List<AnalyticsResponse.DailyStats> dailyTrends = byDate.entrySet().stream()
                .map(entry -> {
                    BigDecimal dayRevenue = entry.getValue().stream()
                            .map(p -> p.getTotalCharge() != null ? BigDecimal.valueOf(p.getTotalCharge()) : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return AnalyticsResponse.DailyStats.builder()
                            .date(entry.getKey().toString())
                            .parcelCount(entry.getValue().size())
                            .revenue(dayRevenue.setScale(2, RoundingMode.HALF_UP))
                            .build();
                })
                .collect(Collectors.toList());

        // Status distribution
        Map<ParcelStatus, Long> statusCounts = parcels.stream()
                .collect(Collectors.groupingBy(Parcel::getStatus, Collectors.counting()));

        long total = parcels.size();
        List<AnalyticsResponse.StatusDistribution> statusDistribution = statusCounts.entrySet().stream()
                .map(entry -> AnalyticsResponse.StatusDistribution.builder()
                        .status(entry.getKey().name())
                        .count(entry.getValue())
                        .percentage(total > 0 ? Math.round(entry.getValue() * 10000.0 / total) / 100.0 : 0.0)
                        .build())
                .sorted(Comparator.comparingLong(AnalyticsResponse.StatusDistribution::getCount).reversed())
                .collect(Collectors.toList());

        // Top stations
        Map<String, List<Parcel>> byStation = parcels.stream()
                .collect(Collectors.groupingBy(Parcel::getDestination));

        List<AnalyticsResponse.StationStats> topStations = byStation.entrySet().stream()
                .map(entry -> {
                    Destination dest = destinationRepository.findByCode(entry.getKey());
                    String stationName = dest != null ? dest.getName() : entry.getKey();
                    BigDecimal stationRevenue = entry.getValue().stream()
                            .map(p -> p.getTotalCharge() != null ? BigDecimal.valueOf(p.getTotalCharge()) : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return AnalyticsResponse.StationStats.builder()
                            .stationCode(entry.getKey())
                            .stationName(stationName)
                            .parcelCount(entry.getValue().size())
                            .revenue(stationRevenue.setScale(2, RoundingMode.HALF_UP))
                            .build();
                })
                .sorted(Comparator.comparingLong(AnalyticsResponse.StationStats::getParcelCount).reversed())
                .limit(10)
                .collect(Collectors.toList());

        return AnalyticsResponse.builder()
                .summary(summary)
                .dailyTrends(dailyTrends)
                .statusDistribution(statusDistribution)
                .topStations(topStations)
                .build();
    }

    // ─── Excel Sheet Builders ─────────────────────────────────────

    private void createParcelDetailsSheet(XSSFWorkbook workbook, List<Parcel> parcels) {
        Sheet sheet = workbook.createSheet("Parcel Details");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        String[] headers = {
                "Tracking #", "Sender Name", "Sender NIC", "Sender Mobile",
                "Receiver Name", "From Station", "To Station", "Train",
                "Parcel Type", "Qty", "Weight (kg)", "Delivery Date",
                "Charges (LKR)", "Status", "Created", "Status Updated"
        };

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        int rowNum = 1;
        for (Parcel p : parcels) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(p.getTrackingNumber() != null ? p.getTrackingNumber() : "");
            row.createCell(1).setCellValue(p.getSenderName() != null ? p.getSenderName() : "");
            row.createCell(2).setCellValue(p.getSenderNic() != null ? p.getSenderNic() : "");
            row.createCell(3).setCellValue(p.getSenderMobile() != null ? p.getSenderMobile() : "");
            row.createCell(4).setCellValue(p.getReceiverName() != null ? p.getReceiverName() : "");
            row.createCell(5).setCellValue(p.getStartingDestination() != null ? p.getStartingDestination() : "");
            row.createCell(6).setCellValue(p.getDestination() != null ? p.getDestination() : "");
            row.createCell(7).setCellValue(p.getTrainNumber() != null ? p.getTrainNumber() : "");
            row.createCell(8).setCellValue(p.getParcelType() != null ? p.getParcelType() : "");
            row.createCell(9).setCellValue(p.getNumberOfParcels() != null ? p.getNumberOfParcels() : 0);

            Cell weightCell = row.createCell(10);
            if (p.getWeightInKg() != null) weightCell.setCellValue(p.getWeightInKg());

            row.createCell(11).setCellValue(p.getDeliveryDate() != null ? p.getDeliveryDate().format(df) : "");

            Cell chargeCell = row.createCell(12);
            if (p.getTotalCharge() != null) chargeCell.setCellValue(p.getTotalCharge());

            row.createCell(13).setCellValue(p.getStatus() != null ? p.getStatus().name() : "");
            row.createCell(14).setCellValue(p.getCreatedDateTime() != null ? p.getCreatedDateTime().format(dtf) : "");
            row.createCell(15).setCellValue(p.getStatusUpdatedAt() != null ? p.getStatusUpdatedAt().format(dtf) : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createSummarySheet(XSSFWorkbook workbook, List<Parcel> parcels,
                                     LocalDateTime start, LocalDateTime end) {
        Sheet sheet = workbook.createSheet("Summary");
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle boldStyle = workbook.createCellStyle();
        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        boldStyle.setFont(boldFont);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        int row = 0;

        // Title
        Row titleRow = sheet.createRow(row++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("TrainParcelAdvisor SL - Parcel Report Summary");
        titleCell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));
        row++;

        // Report period
        Row periodRow = sheet.createRow(row++);
        periodRow.createCell(0).setCellValue("Report Period:");
        periodRow.getCell(0).setCellStyle(boldStyle);
        periodRow.createCell(1).setCellValue(start.format(dtf) + "  to  " + end.format(dtf));
        row++;

        // Summary stats
        BigDecimal totalRevenue = parcels.stream()
                .map(p -> p.getTotalCharge() != null ? BigDecimal.valueOf(p.getTotalCharge()) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double avgWeight = parcels.stream()
                .filter(p -> p.getWeightInKg() != null)
                .mapToDouble(Parcel::getWeightInKg)
                .average().orElse(0.0);

        String[][] summaryData = {
                {"Total Parcels", String.valueOf(parcels.size())},
                {"Total Revenue (LKR)", totalRevenue.setScale(2, RoundingMode.HALF_UP).toString()},
                {"Average Weight (kg)", String.format("%.2f", avgWeight)},
                {"Generated At", LocalDateTime.now().format(dtf)},
        };

        for (String[] data : summaryData) {
            Row r = sheet.createRow(row++);
            r.createCell(0).setCellValue(data[0]);
            r.getCell(0).setCellStyle(boldStyle);
            r.createCell(1).setCellValue(data[1]);
        }
        row++;

        // Status breakdown
        Row statusTitle = sheet.createRow(row++);
        statusTitle.createCell(0).setCellValue("Status");
        statusTitle.getCell(0).setCellStyle(headerStyle);
        statusTitle.createCell(1).setCellValue("Count");
        statusTitle.getCell(1).setCellStyle(headerStyle);

        Map<ParcelStatus, Long> statusCounts = parcels.stream()
                .collect(Collectors.groupingBy(Parcel::getStatus, Collectors.counting()));

        for (Map.Entry<ParcelStatus, Long> entry : statusCounts.entrySet()) {
            Row r = sheet.createRow(row++);
            r.createCell(0).setCellValue(entry.getKey().name());
            r.createCell(1).setCellValue(entry.getValue());
        }

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
    }

    private CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDateStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        CreationHelper helper = workbook.getCreationHelper();
        style.setDataFormat(helper.createDataFormat().getFormat("yyyy-mm-dd"));
        return style;
    }
}
