package org.slrparcelwebbe.utils;

public class ResponseUtil {

    private ResponseUtil(){
        throw new IllegalArgumentException("This is a utility class and cannot be instantiated");
    }

    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL SERVER ERROR";

    public static final int SUCCESS_CODE = 200;
    public static final int INTERNAL_SERVER_ERROR_CODE = 500;
    public static final int FAILED_CODE = 400;
}
