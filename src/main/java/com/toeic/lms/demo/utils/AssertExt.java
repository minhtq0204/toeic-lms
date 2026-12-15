package com.toeic.lms.demo.utils;

import org.springframework.util.Assert;

import java.util.Arrays;

public class AssertExt extends Assert {
    public static  void isNull(Object object,String msg){
        if(DataUtils.isNull(object)) throw new IllegalArgumentException(msg);
    }
    public static  void isTrue(boolean object,String msg){
        if(object) throw new IllegalArgumentException(msg);
    }
    public static void inListItem(String item,String[] checkItem,String msg){
        try {
            if(!Arrays.asList(checkItem).contains(item))  throw new IllegalArgumentException(msg);
        }catch (Exception e){
            throw new IllegalArgumentException(msg);
        }

    }
}
