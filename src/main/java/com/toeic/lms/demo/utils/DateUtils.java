package com.toeic.lms.demo.utils;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;


public class DateUtils {
    public static final String DATE_FORMAT_YYYY_MM_DD = "yyyy-MM-dd";

    public static final String DATE_FORMAT_DD_MM_YYYY_HH_MM = "dd-MM-yyyy HH:mm";

    public static final String DATE_FORMAT_DD_MM_YYYY_HH_MM_SS = "dd-MM-yyyy HH:mm:ss";

    public static final String DATE_FORMAT_YYYYMMDD = "yyyyMMdd";

    public static Date stringToDate(String time, String format) {
        if (DataUtils.isNull(time) || DataUtils.isNull(format)) {
            return null;
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        Date date;
        try {
            date = simpleDateFormat.parse(time);
        } catch (ParseException e) {
            date = null;
        }
        return date;
    }
    public static Date longToDate(long time) {
        if (time < 1) {
            return null;
        }

        try {
            return new Date(time);
        } catch (Exception e) {

        }
        return null;
    }


    public static Date stringToDateStartDay(Date date) {
        if(date != null){
            Calendar calendar = Calendar.getInstance(new Locale("en","US"));
            calendar.setTime(date);
            calendar.set(Calendar.HOUR_OF_DAY,0);
            calendar.set(Calendar.MINUTE,0);
            calendar.set(Calendar.SECOND,0);
            return calendar.getTime();
        }
        return null;
    }
    public static Date stringToDateEndDay(Date date) {
        if (date != null) {
            Calendar calendar = Calendar.getInstance(new Locale("en", "US"));
            calendar.setTime(date);
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            return calendar.getTime();
        }
        return null;
    }
    public static Date beforeOneMonth() {
            Calendar calendar = Calendar.getInstance(new Locale("en","US"));
            calendar.add(Calendar.MONTH, -1);
            return calendar.getTime();
    }
    public static Date beforeOneMonth(int m) {
        Calendar calendar = Calendar.getInstance(new Locale("en","US"));
        calendar.add(Calendar.MONTH, -m);
        return calendar.getTime();
    }
    public static Date currentDate() {
        Calendar calendar = Calendar.getInstance(new Locale("en","US"));
        return calendar.getTime();
    }

    public static Date strOrLongToDate(String time){
        Date dateLong = longToDate(StringUtils.strToLong(time));
        if(dateLong != null){
            return dateLong;
        }
        Date dateStr = stringToDate(time,DATE_FORMAT_YYYY_MM_DD);
        return dateStr;
    }
    public static boolean isValidateFromToDate(Date from,Date to){
        if(from == null | to == null){
            return false;
        }
        return to.compareTo(from) > 0;
    }
    public static String getCurrentDate() {

        try {
            String pattern = "ddMMyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String date = simpleDateFormat.format(new Date());
            return date;
        }catch (Exception e){
            e.printStackTrace();
        }
        return "";
    }

    public static String convertDateToString(Date date, String pattern) {
        if (date == null) {
            return "";
        }
        try {
            SimpleDateFormat datefm = new SimpleDateFormat(pattern);
            return datefm.format(date);
        } catch (Exception e) {
            return null;
        }
    }

    public static Date addToDate(Date date, int month, int day, int hour, int minutes, int second) {
        if (date == null) {
            return null;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, month);
        calendar.add(Calendar.DAY_OF_MONTH, day);
        calendar.add(Calendar.HOUR, hour);
        calendar.add(Calendar.MINUTE, minutes);
        calendar.add(Calendar.SECOND, second);
        return calendar.getTime();
    }

    public static void main(String[] args) {
        System.out.println(stringToDateEndDay(new Date()));
    }

    public static long stringToLong(String to){
        try {
            return Long.parseLong(to);
        }catch (Exception e){

        }
        return -9991;
    }
    public static double stringToDouble(String to){
        try {
            return Double.parseDouble(to);
        }catch (Exception e){

        }
        return -9991;
    }

    public static Date getEndDate(Date start) {
        if (!DataUtils.isNull(start)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(start);
            calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) + 1);
            calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH) - 1);
            return calendar.getTime();
        }
        else {
            return null;
        }

    }
    public static Date getStartDayDate(Date start) {
        if (!DataUtils.isNull(start)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(start);
            calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) - 1);
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            return calendar.getTime();
        }
        else {
            return null;
        }
    }

    public static Date getStartDateOfMonth(Date date) {
        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        return Date.from(localDate.withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static Date getEndDateOfMonth(Date date) {
        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        YearMonth yearMonth = YearMonth.from(localDate);
        LocalDate lastDayOfMonth = yearMonth.atEndOfMonth();
        return Date.from(lastDayOfMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static String convertDateToExportExel(Date date) {
        return convertDateToString(date, DATE_FORMAT_DD_MM_YYYY_HH_MM_SS);
    }


    /**
     * @param value Date
     * @return String
     */
    public static String date2yyyyMMddHHMMssNoSlash(Date value) {
        if (value != null) {
            SimpleDateFormat dateTimeNoSlash = new SimpleDateFormat("ddMMyyyyHHmmss");
            String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 5);

            // Kết hợp timestamp + UUID (29 ký tự)
            return dateTimeNoSlash.format(value) + uuid;
        }
        return "";
    }

    public static Long getDaysBetween(Date fromDate, Date toDate) {
        long diffInMillis = toDate.getTime() - fromDate.getTime();
        return TimeUnit.MILLISECONDS.toDays(diffInMillis);
    }
}
