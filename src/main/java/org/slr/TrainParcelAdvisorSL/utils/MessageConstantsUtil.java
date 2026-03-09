package org.slr.TrainParcelAdvisorSL.utils;

public class MessageConstantsUtil {

    private MessageConstantsUtil() {
        throw new IllegalArgumentException("This is a utility class and cannot be instantiated");
    }

    // Login
    public static final String INVALID_USERNAME = "Invalid Username. Recheck and try again";
    public static final String INVALID_CREDENTIALS = "Invalid Username or Password. Recheck and try again";
    public static final String LOGIN_ATTEMPTS_EXCEEDED_PREFIX = "Login attempts exceeded, try again after ";
    public static final String LOGIN_ATTEMPTS_EXCEEDED_SUFFIX_SEC = " seconds..";
    public static final String LOGIN_ATTEMPTS_EXCEEDED_SUFFIX_MIN = " minutes..";
    public static final String LOGIN_SUCCESSFUL = "Logged in successfully";
    public static final String USER_STATUS_PENDING = "Awaiting Admin Approval. Please Contact the Admin";
    public static final String USER_STATUS_DISABLED = "User Has Disabled. Please Contact the Admin";

    // SignUp
    public static final String USERNAME_ALREADY_EXISTS = "Username already exists.";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists.";
    public static final String NIC_ALREADY_EXISTS = "NIC already exists. ";
    public static final String MOBILE_ALREADY_EXISTS = "Mobile Number already exists.";
    public static final String SIGN_UP_SUCCESSFUL = "User registered successfully.";
}
