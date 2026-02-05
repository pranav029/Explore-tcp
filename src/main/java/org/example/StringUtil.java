package org.example;

public class StringUtil {
    private static final String NUMBER_PATTERN = "-?\\d+(\\.\\d+)?";
    public static final String ERROR_MARKER = "ERROR";
    public static final String INVALID_REQUEST = "INVALID REQUEST";
    public static final String OK = "OK";
    public static final String NOT_FOUND = "NOT FOUND";
    public static final byte END_MARKER = 0x03;

    public static boolean isNumeric(String str) {
        return str != null && str.matches(NUMBER_PATTERN);
    }

    public static boolean isError(byte[] data) {
        return ERROR_MARKER.equals(new String(data));
    }

    public static boolean isRequestEnd(byte[] data) {
        return data.length == 1 && data[0] == END_MARKER;
    }

    public static boolean isInvalidRequest(byte[] data) {
        return INVALID_REQUEST.equals(new String(data));
    }

    public static byte[] InvalidRequest() {
        return getBytes(INVALID_REQUEST);
    }

    public static byte[] Ok() {
        return getBytes(OK);
    }

    public static byte[] BadRequest() {
        return getBytes("BAD REQUEST");
    }

    public static byte[] NotFound() {
        return getBytes(NOT_FOUND);
    }

    private static byte[] getBytes(String value) {
        return value.getBytes();
    }

}
