package com.toeic.lms.demo.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class StringUtils {
    private static final String ALPHA_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHA_NUMERIC = "0123456789";

    // function to generate a random string of length n

    public static String genOderCode(){
        try {
            return getAlphaNumericString(1,ALPHA_STRING)
                    +getAlphaNumericString(9,ALPHA_STRING+ALPHA_NUMERIC);
        }catch (Exception e){
            return getAlphaNumericString(1,ALPHA_STRING)
                    +getAlphaNumericString(9,ALPHA_STRING+ALPHA_NUMERIC);
        }

    }
    public static String getAlphaNumericString(int n,String AlphaNumericString)
    {

        // create StringBuffer size of AlphaNumericString
        StringBuilder sb = new StringBuilder(n);

        for (int i = 0; i < n; i++) {

            // generate a random number between
            // 0 to AlphaNumericString variable length
            int index
                    = (int)(AlphaNumericString.length()
                    * Math.random());

            // add Character one by one in end of sb
            sb.append(AlphaNumericString
                    .charAt(index));
        }

        return sb.toString();
    }

    public static String randomOrderCode() {
        String str = "";
        String strNum = "";

        for (int i = 0; i < 4; i++) {
            int index = getRandomNumberInRange(0, ALPHA_STRING.length() - 1);
            int indexNumber = getRandomNumberInRange(0, ALPHA_NUMERIC.length() - 1);
            try {
                str += ALPHA_STRING.subSequence(index, index+1);
                strNum += ALPHA_NUMERIC.subSequence(indexNumber, indexNumber + 1);
            } catch (Exception e) {
                e.printStackTrace();
                randomOrderCode();
            }

        }

        return str + strNum;
    }
    private static int getRandomNumberInRange(int min, int max) {

        if (min >= max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        Random r = new Random();
        return r.nextInt((max - min) + 1) + min;
    }

    public static long strToLong(String number){
        try {
            return Long.parseLong(number);
        }catch (NumberFormatException e){
            return -1;
        }
    }
    public static int strToInt(String number){
        try {
            return Integer.parseInt(number);
        }catch (NumberFormatException e){
            return -1;
        }
    }
    public static List<String> strToList(String lst, String splitText){
        List<String> strings = new ArrayList<>();
        if(!DataUtils.isNull(lst)){
            try {
                strings.addAll(Arrays.asList(lst.split(splitText)));
            }catch (Exception e){
            }
        }
        return strings;
    }
    public static String objectToString(Object o) {
        if (o != null)
            return o.toString();
        else
            return null;
    }

    public static List<String> convertPhones(String lst){
        List<String> results = new ArrayList<>();
        if(lst.startsWith("2")){
            results.add(lst);
            results.add("856"+lst);
            results.add("0"+lst);
        } else if (lst.startsWith("0")) {
            results.add(lst);
            results.add("856"+lst);
            results.add(lst.substring(1));
        }
        else if (lst.startsWith("856")) {
            results.add(lst);
            String s = lst.substring(3);
            results.add(s);
            results.add("0"+s);
        }else {
            results.add(lst);
        }
        return results;
    }




}
