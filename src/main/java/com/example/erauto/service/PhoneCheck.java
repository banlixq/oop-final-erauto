package com.example.erauto.service;

// kyrgyz phone: +996 703 111 361 or 0703 111 361
public class PhoneCheck {
    public static boolean isValid(String phone) {
        if (phone == null) return false;
        String digits = phone.replaceAll("[\\s()-]", "");
        return digits.matches("(\\+996|0)\\d{9}");
    }

    // "0703 111 361" and "+996 703-111-361" -> "+996703111361", so one phone = one account
    public static String normalize(String phone) {
        String digits = phone.replaceAll("[\\s()-]", "");
        return digits.startsWith("0") ? "+996" + digits.substring(1) : digits;
    }
}
