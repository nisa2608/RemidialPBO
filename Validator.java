package klinik.util;

/**
 * Kelas utilitas validasi input berbasis String Method (STRING METHOD).
 */
public class Validator {

    public static boolean isKosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    public static boolean isNomorTelepon(String teks) {
        if (isKosong(teks)) return false;
        String trimmed = teks.trim();
        return trimmed.startsWith("0") && trimmed.chars().allMatch(Character::isDigit)
                && trimmed.length() >= 10 && trimmed.length() <= 14;
    }

    public static String kapitalisasiAwal(String teks) {
        if (isKosong(teks)) return teks;
        String t = teks.trim().toLowerCase();
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }
}
