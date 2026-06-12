package com.lifelink.util;

public final class DataMaskingUtil {

    private DataMaskingUtil() {}

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) {
            return "XXXX";
        }
        if (phone.length() == 10) {
            return phone.substring(0, 2) + "XXXXXX" + phone.substring(8);
        }
        return phone.substring(0, 2) + "XXXX" + phone.substring(phone.length() - 2);
    }
}
