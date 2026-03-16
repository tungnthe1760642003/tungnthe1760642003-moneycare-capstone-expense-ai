package com.ai.expense.util;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Utility class for handling Vietnam timezone (Asia/Ho_Chi_Minh) consistently
 * across the application.
 */
public class TimeZoneUtil {
    
    public static final ZoneId VIETNAM_ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");
    
    /**
     * Get current OffsetDateTime in Vietnam timezone
     */
    public static OffsetDateTime nowOffsetDateTime() {
        return OffsetDateTime.now(VIETNAM_ZONE_ID);
    }
    
    /**
     * Convert LocalDate to OffsetDateTime at start of day in Vietnam timezone
     */
    public static OffsetDateTime dateToOffsetDateTime(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.atStartOfDay(VIETNAM_ZONE_ID).toOffsetDateTime();
    }
    
    /**
     * Convert OffsetDateTime to Vietnam timezone
     */
    public static OffsetDateTime toVietnamOffsetDateTime(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.atZoneSameInstant(VIETNAM_ZONE_ID).toOffsetDateTime();
    }
    
    /**
     * Get ZoneId for Vietnam timezone
     */
    public static ZoneId getVietnamZoneId() {
        return VIETNAM_ZONE_ID;
    }
}
