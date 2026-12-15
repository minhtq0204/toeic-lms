package com.toeic.lms.demo.utils;


import java.math.BigDecimal;
import java.text.DecimalFormat;

public class NumberUtils {

    public static final String COUNTRY_CODE = "95";

    private NumberUtils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Standard ISDN.
     *
     * @param msisdn
     *            the msisdn
     * @return the string
     */
    public static String standardISDN(String msisdn) {
        try {
            if (msisdn.startsWith(COUNTRY_CODE)) {
                return msisdn.substring(COUNTRY_CODE.length());
            } else if (msisdn.startsWith("0")) {
                return msisdn.substring(1);
            }
            return msisdn;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Format MSISDN.
     *
     * @param isdn
     *            the isdn
     * @return the string
     */
    public static String formatMSISDN(String isdn) {
        try {
            if (isdn.startsWith("0")) {
                return COUNTRY_CODE + isdn.substring(1);
            } else
            if (!isdn.startsWith(COUNTRY_CODE)) {
                return COUNTRY_CODE + isdn;
            }
            return isdn;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Format money.
     *
     * @param isdn
     *            the amount
     * @return the string
     */
    public static String formatMoney(Object object) {
        if (object == null) {
            return "0";
        }

        BigDecimal amount = new BigDecimal(object.toString());
        return new DecimalFormat("###,###,###,###,###").format(amount);
    }

}
