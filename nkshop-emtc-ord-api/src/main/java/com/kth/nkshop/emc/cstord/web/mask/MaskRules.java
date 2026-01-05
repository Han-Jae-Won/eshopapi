package com.kth.nkshop.emc.cstord.web.mask;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MaskRules {

    private static final String STAR = "*";

    public static String maskName(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.length() <= 1) {
            return STAR;
        }
        return value.substring(0, value.length() - 1) + STAR;
    }

    public static String maskTelMiddle(String value) {
        if (value == null || value.length() < 2) {
            return value;
        }
        return value.substring(0, value.length() - 2) + "**";
    }

    public static String maskTelLast(String value) {
        if (value == null || value.length() < 1) {
            return value;
        }
        return "*" + value.substring(1);
    }

    public static String maskTel(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        if (value.contains("-")) {
            String[] parts = value.split("-");
            if (parts.length == 3) {
                String area = parts[0];
                String mid = parts[1];
                String last = parts[2];

                if (mid.length() >= 2) {
                    mid = mid.substring(0, mid.length() - 2) + "**";
                }
                if (last.length() >= 1) {
                    last = "*" + last.substring(1);
                }
                return area + "-" + mid + "-" + last;
            }
            return value;
        }

        String digits = value.replaceAll("\\D", "");
        if (digits.length() == 11) {
            String area = digits.substring(0, 3);
            String mid = digits.substring(3, 7);
            String last = digits.substring(7, 11);

            if (mid.length() >= 2) {
                mid = mid.substring(0, mid.length() - 2) + "**";
            }
            if (last.length() >= 1) {
                last = "*" + last.substring(1);
            }
            return area + "-" + mid + "-" + last;
        }
        if (digits.length() == 10) {
            String area = digits.substring(0, 3);
            String mid = digits.substring(3, 6);
            String last = digits.substring(6, 10);

            if (mid.length() >= 2) {
                mid = mid.substring(0, mid.length() - 2) + "**";
            }
            if (last.length() >= 1) {
                last = "*" + last.substring(1);
            }
            return area + "-" + mid + "-" + last;
        }
        return value;
    }

    public static String maskEmail(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        Pattern pattern = Pattern.compile("^([^@]+)@(.+)$");
        Matcher matcher = pattern.matcher(value);
        if (matcher.matches()) {
            String id = matcher.group(1);
            String domain = matcher.group(2);
            if (id.length() > 3) {
                return id.substring(0, id.length() - 3) + "***@" + domain;
            }
            return repeat(STAR, id.length()) + "@" + domain;
        }
        return value;
    }

    public static String maskWebMmrId(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        Pattern emailPattern = Pattern.compile("^([^@]+)@(.+)$");
        Matcher matcher = emailPattern.matcher(value);
        if (matcher.matches()) {
            String id = matcher.group(1);
            String domain = matcher.group(2);
            if (id.length() > 3) {
                return id.substring(0, id.length() - 3) + "***@" + domain;
            }
            return repeat(STAR, id.length()) + "@" + domain;
        }

        if (value.length() <= 3) {
            return repeat(STAR, value.length());
        }
        return value.substring(0, value.length() - 3) + "***";
    }

    public static String maskAddress(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        Pattern roadPattern = Pattern.compile("^(.+(?:로|길))\\s*(\\d.*)$");
        Matcher roadMatcher = roadPattern.matcher(value);
        if (roadMatcher.matches()) {
            return roadMatcher.group(1) + " ****";
        }

        Pattern jibunPattern = Pattern.compile("^(.+(?:동|리|가))\\s*(\\d.*)$");
        Matcher jibunMatcher = jibunPattern.matcher(value);
        if (jibunMatcher.matches()) {
            return jibunMatcher.group(1) + " ****";
        }

        int lastSpaceIdx = value.lastIndexOf(" ");
        if (lastSpaceIdx > 0) {
            return value.substring(0, lastSpaceIdx) + " ****";
        }
        return value;
    }

    public static String maskAddressDetail(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return "****";
    }

    public static String maskNameAddress(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        int commaIdx = value.indexOf(",");
        if (commaIdx > 0) {
            String namePart = value.substring(0, commaIdx).trim();
            String addressPart = value.substring(commaIdx + 1).trim();
            String maskedName = maskName(namePart);
            String maskedAddress = maskAddress(addressPart);
            return maskedName + ", " + maskedAddress;
        }

        return maskAddress(value);
    }

    public static String maskBirthday(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.length() <= 4) {
            return repeat(STAR, value.length());
        }
        return value.substring(0, value.length() - 4) + "****";
    }

    public static String maskAccount(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        String digits = value.replaceAll("\\D", "");
        if (digits.length() < 8) {
            return value;
        }
        String last4 = digits.substring(digits.length() - 4);
        String first = digits.substring(0, digits.length() - 8);
        return first + "****-" + last4;
    }

    public static String maskCard(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        String digits = value.replaceAll("\\D", "");
        if (digits.length() < 12) {
            return value;
        }
        String last4 = digits.substring(digits.length() - 4);
        String first = digits.substring(0, digits.length() - 8);
        return first + "****" + last4;
    }

    public static String maskFull(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return repeat(STAR, value.length());
    }

    public static String maskCustomsCode(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.length() <= 5) {
            return repeat(STAR, value.length());
        }
        return value.substring(0, value.length() - 5) + "*****";
    }

    public static boolean isMasked(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        return value.contains(STAR);
    }

    public static boolean isMaskedName(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        return value.endsWith(STAR);
    }

    public static boolean isMaskedTel(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        return value.contains("**") || value.contains("*-") || value.contains("-*");
    }

    private static String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
}
