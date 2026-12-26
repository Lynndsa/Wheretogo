package com.example.wheretogobackend.service;

final class PhoneNormalizer {
    private static final String LIBRARY = System.getProperty("phone.library");

    static {
        if (LIBRARY != null) {
            System.load(LIBRARY);
        }
    }

    private PhoneNormalizer() {}

    private static native int prefixLength(String phone);

    static String normalize(String phone) {
        if (LIBRARY == null) {
            return phone.replaceFirst("^(?:\\+7|8)", "7");
        }
        int length = prefixLength(phone);
        return length == 0 ? phone : "7" + phone.substring(length);
    }
}
