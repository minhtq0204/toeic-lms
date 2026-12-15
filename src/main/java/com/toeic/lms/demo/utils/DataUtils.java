package com.toeic.lms.demo.utils;

import org.apache.cxf.common.util.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class DataUtils {
	public final static Logger logger = LogManager.getLogger(DataUtils.class);
	private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,###");

	public static void main(String[] args) {
		DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance();
		symbols.setDecimalSeparator('.');
		DecimalFormat format = new DecimalFormat("#.#####", symbols);
		System.out.println(format.format(0.9));
	}
	public static String valueOf(long input) {
		return NUMBER_FORMAT.format(input);
	}
	private DataUtils() {
	}
	public static boolean isNumericLong(String strNum) {
		if (strNum == null) {
			return false;
		}
		try {
			double d = Long.parseLong(strNum);
		} catch (NumberFormatException nfe) {
			return false;
		}
		return true;
	}

	public static boolean isNumericDouble(String strNum) {
		if (strNum == null) {
			return false;
		}
		try {
			Double d = Double.parseDouble(strNum);
		} catch (NumberFormatException nfe) {
			return false;
		}
		return true;
	}
	public static <T> boolean isNull(T obj) {
		if (obj == null) {
			return true;
		}
		if (obj instanceof String) {
			return StringUtils.isEmpty((String) obj);
		}

		if(obj instanceof Collection){
			return ((Collection) obj).isEmpty();
		}
		return false;
	}
	public static boolean inListItem(String item,String[] checkItem){
		try {
			if(Arrays.asList(checkItem).contains(item)){
				return true;
			}
		}catch (Exception e){
		}
		return false;

	}
	public static boolean isNull(String obj) {
		return StringUtils.isEmpty((String) obj);
	}

	public static <T> boolean isEmptyList(List<T> list) {
		if (list != null && !list.isEmpty()) {
			return list.size() == 1 && isNull(list.get(0));
		} else {
			return true;
		}
	}

	public static boolean isNullObject(Object obj1) {
		if (obj1 == null) {
			return true;
		}
		if (obj1 instanceof String) {
			return isNullOrEmpty(obj1.toString());
		}
		if (obj1 instanceof List) {
			return ((List) obj1).isEmpty();
		}
		return false;
	}

	public static boolean isNullOrEmpty(CharSequence cs) {
		return nullOrEmpty(cs);
	}

	public static boolean nullOrEmpty(CharSequence cs) {
		int strLen;
		if (cs == null || (strLen = cs.length()) == 0) {
			return true;
		}
		for (int i = 0; i < strLen; i++) {
			if (!Character.isWhitespace(cs.charAt(i))) {
				return false;
			}
		}
		return true;
	}


	public static Short safeToShort(Object obj1, Short defaultValue) {
		Short result = defaultValue;
		if (obj1 != null) {
			try {
				result = Short.parseShort(obj1.toString());
			} catch (Exception ignored) {
			}
		}

		return result;
	}


	/**
	 * @param obj1
	 * @param defaultValue
	 * @return
	 * @author phuvk
	 */
	public static int safeToInt(Object obj1, int defaultValue) {
		int result = defaultValue;
		if (obj1 != null) {
			try {
				result = Integer.parseInt(obj1.toString());
			} catch (Exception ignored) {
			}
		}

		return result;
	}

	public static String safeToString(Object obj1, String defaultValue) {
		if (obj1 == null) {
			return defaultValue;
		}

		return obj1.toString();
	}


	public static String safeToString(Object obj1) {
		return safeToString(obj1, "");
	}

	public static Long safeToLong(Object obj1, Long defaultValue) {
		Long result = defaultValue;
		if (obj1 != null) {
			if (obj1 instanceof BigDecimal) {
				return ((BigDecimal) obj1).longValue();
			}
			if (obj1 instanceof BigInteger) {
				return ((BigInteger) obj1).longValue();
			}
			try {
				result = Double.valueOf(Double.parseDouble(obj1.toString())).longValue();
			} catch (Exception ignored) {
			}
		}

		return result;
	}public static Long safeImport(Object obj1, Long defaultValue) {
		Long result = defaultValue;
		if (obj1 != null) {

			try {
				return  Math.round(Double.parseDouble(obj1.toString()));
			} catch (Exception ignored) {
			}
		}
		return result;
	}


	public static Double safeStringToDouble(Object obj1, Double defaultValue) {
		Double result = defaultValue;
		if (obj1 != null) {
			try {
				result = Double.parseDouble(obj1.toString());
			} catch (Exception ignored) {
			}
		}

		return result;
	}

	public static Long safeToLong(Object obj1) {
		return safeToLong(obj1, 0L);
	}

	public static Double safeToDouble(Object obj1, Double defaultValue) {
		Double result = defaultValue;
		if (obj1 != null) {
			try {
				result = Double.parseDouble(obj1.toString());
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		}

		return result;
	}

	public static List<String> convertStringToList(String inputString, String split) {
		List<String> lst = new ArrayList<>();
		try {
			if (inputString != null && !"".equals(inputString.trim())) {
				String[] str = inputString.split(split);
				if (str != null && str.length > 0) {
					for (int i = 0; i < str.length; i++) {
						if (str[i] != null && !"".equals(str[i].trim())) {
							lst.add(str[i].trim());
						}
					}
				}
			}
		} catch (Exception ex) {
			logger.error(ex.getMessage(), ex);
		}
		return lst;
	}

	public static boolean isNumeric(String str) {
		return str.matches("-?\\d+(\\.\\d+)?");
	}



}
