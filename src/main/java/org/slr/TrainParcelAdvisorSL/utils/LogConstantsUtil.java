package org.slr.TrainParcelAdvisorSL.utils;

public class LogConstantsUtil {

    private LogConstantsUtil() {
        throw new IllegalArgumentException("This is a utility class and cannot be instantiated");
    }

    // Common
    public static final String EXCEPTION_ERROR = "Error : ";

    // Login
    public static final String INVALID_USERNAME_PASSWORD = "Login failed. Invalid Username or Password";
    public static final String LOGIN_ATTEMPTS_EXCEEDED = "Login attempts exceeded, Try again after 5 minutes..";
    public static final String INVALID_USERNAME = "Invalid Username: ";
    public static final String PENDING_USER = "User Status Pending";
    public static final String DISABLED_USER = "User Status Disabled";
}
