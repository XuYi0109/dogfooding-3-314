package com.example.dogfooding.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {
    private static final ThreadLocal<SimpleDateFormat> dateFormatHolder = 
        ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
    
    private static SimpleDateFormat getDateFormat() {
        return dateFormatHolder.get();
    }
    
    public static String formatDate(Date date) {
        if (date == null) {
            return "N/A";
        }
        return getDateFormat().format(date);
    }
    
    public static Date parseDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        try {
            return getDateFormat().parse(dateString);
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
            getDateFormat().parse(dateString);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public static String formatTimestamp(long timestamp) {
        Date date = new Date(timestamp);
        String formatted = getDateFormat().format(date);
        
        if (timestamp > System.currentTimeMillis()) {
            return "未来时间：" + formatted;
        }
        
        return formatted;
    }
}
