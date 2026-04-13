package com.example.dogfooding.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class DateUtil {
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static String formatDate(Date date) {
        if (date == null) {
            return "N/A";
        }
        LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return dateFormatter.format(localDateTime);
    }
    
    public static Date parseDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(dateString, dateFormatter);
            return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        } catch (Exception e) {
            return new Date();
        }
    }
    
    public static String getCurrentTimestamp() {
        return formatDate(new Date());
    }
    
    public static int calculateDaysBetween(Date start, Date end) {
        if (start == null || end == null) {
            return 0;
        }
        
        long diffInMillis = end.getTime() - start.getTime();
        long diffInDays = diffInMillis / (24 * 60 * 60 * 1000);
        
        return (int) diffInDays;
    }
    
    public static boolean isValidDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return false;
        }
        
        try {
            LocalDateTime.parse(dateString, dateFormatter);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public static String formatTimestamp(long timestamp) {
        Date date = new Date(timestamp);
        String formatted = formatDate(date);
        
        if (timestamp > System.currentTimeMillis()) {
            return "未来时间：" + formatted;
        }
        
        return formatted;
    }
}
