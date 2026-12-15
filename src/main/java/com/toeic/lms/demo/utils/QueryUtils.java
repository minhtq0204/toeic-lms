package com.toeic.lms.demo.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class QueryUtils {

	public static String format(String input) {
		if (DataUtils.isNull(input)) {
			return null;
		}
		return input.trim();
	}

	public static String appendPercent(String input) {
		if (DataUtils.isNull(input)) {
			return null;
		}
		return "%" + input.trim().toLowerCase() + "%";
	}

	public static List<String> formatList(List<String> input) {
		if (DataUtils.isNull(input)) {
			return null;
		}
		return input.stream().map(t -> t.trim()).collect(Collectors.toList());
	}

	
	public static String formatKeyworkLike(String input){
		if (DataUtils.isNull(input) || input.isEmpty()) return null;
		return "%"+input.toLowerCase()+"%";
	}

	public static String formatToLowerCase(String input){
		if (DataUtils.isNull(input) || input.isEmpty()) return null;
		return input.toLowerCase().trim();
	}

	public static <T> List<List<T>> partitionList(List<T> list, int size) {
		List<List<T>> partitions = new ArrayList<>();
		for (int i = 0; i < list.size(); i += size) {
			partitions.add(list.subList(i, Math.min(i + size, list.size())));
		}
		return partitions;
	}


}
