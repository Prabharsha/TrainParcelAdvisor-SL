package org.slr.TrainParcelAdvisorSL.utils;

public class ResponseUtil {

    private ResponseUtil() {
        throw new IllegalStateException("This is utility class");
    }

    public static final int SUCCESS_CODE = 200;
    public static final int FAILED_CODE = 400;
    public static final int INTERNAL_SERVER_ERROR_CODE = 500;
    public static final String SUCCESS = "Success";
    public static final String FAILED = "Failed";
    public static final String INTERNAL_SERVER_ERROR = "Internal Server Error";
}
