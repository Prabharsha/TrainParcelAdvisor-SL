package org.slrparcelwebbe.utils;

import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.logging.Logger;

@Component
public class DateTimeUtil {
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    public static LocalDate convertToLocalDateViaMilisecond(Date dateToConvert) {
        return Instant.ofEpochMilli(dateToConvert.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    public static LocalTime convertToLocalTimeViaInstant(Date timeToConvert) {
        return Instant.ofEpochMilli(timeToConvert.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalTime();
    }

    public static String getDateTime(LocalDateTime dateTime) {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("hh.mm a - dd.MM.yyyy");
        return dateTime.format(dateFormat);
    }

    public static String getFormattedDate(LocalDateTime date) {
        if (date != null) {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            return date.format(dateTimeFormatter);
        } else {
            return "N/A";
        }
    }

    public static String getYearMonthDateFormat(LocalDateTime createdAt) {
        if (createdAt != null) {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            return createdAt.format(dateTimeFormatter);
        } else {
            return null;
        }
    }

    public static LocalDateTime stringDateConvertIntoLocalDateTime(String createdAt) {
        if (createdAt != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate ld = LocalDate.parse(createdAt, formatter);
            return LocalDateTime.of(ld, LocalDateTime.now().toLocalTime());
        } else {
            return null;
        }
    }

    public static String getCurrentTime() {
        LocalDateTime now = LocalDateTime.now();
        String time = now.format(DateTimeFormatter.ofPattern("hh:mm a"));
        LOGGER.info("Current time: " + time);
        return time;
    }

    public static String convertDateFormat(String originalDateStr) {
        // Define the formatter for the original date format
        DateTimeFormatter originalFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        // Parse the original date string to LocalDate
        LocalDate originalDate = LocalDate.parse(originalDateStr, originalFormatter);

        // Define the formatter for the desired date format
        DateTimeFormatter desiredFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        // Format the date to the desired format
        // Return the formatted date string
        return originalDate.format(desiredFormatter);
    }


    public static LocalDateTime convertStringToLocalDateTime(String dates, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return LocalDateTime.parse(dates, formatter);
    }

    public static LocalDateTime convertStringToDateTime(String dateString) {
        // Define the date format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh.mm a - dd.MM.yyyy");

        // Parse the string to LocalDateTime
        return LocalDateTime.parse(dateString, formatter);
    }

    public static String getPast30DaysDate(LocalDate date) {

        // Subtract 30 days to get the past date
        LocalDate pastDate = date.minusDays(30);

        // Format the dates
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        return pastDate.format(formatter);

    }
    public static String oneMonthLater(String date) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate currentDate = LocalDate.parse(date, dateFormatter);
        LocalDate newDate = currentDate.plusMonths(1);
        return newDate.format(dateFormatter);
    }

    public static LocalDateTime getStartOfTheDay() {
        LocalDate now = LocalDate.now();
        return now.atStartOfDay();
    }

    public static LocalDateTime getEndOfTheDay() {
        LocalDate now = LocalDate.now();
        return LocalDateTime.of(now, LocalTime.MAX);
    }
}
