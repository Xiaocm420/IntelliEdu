package com.intelliedu.common;

import java.util.regex.Pattern;

/**
 * 表单校验工具：Service 层统一使用，保证前端绕过校验时后端仍然拦截。
 */
public final class Validate {

    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private Validate() {
    }

    /** 必填文本，去空格后校验长度 */
    public static String required(String value, String label, int maxLength) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new BusinessException(label + "不能为空");
        }
        if (text.length() > maxLength) {
            throw new BusinessException(label + "长度不能超过 " + maxLength + " 个字符");
        }
        return text;
    }

    /** 选填文本，空值返回 null，避免存入空字符串 */
    public static String optional(String value, String label, int maxLength) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > maxLength) {
            throw new BusinessException(label + "长度不能超过 " + maxLength + " 个字符");
        }
        return text;
    }

    public static String pattern(String value, Pattern pattern, String message) {
        if (value != null && !value.isEmpty() && !pattern.matcher(value).matches()) {
            throw new BusinessException(message);
        }
        return value;
    }

    public static String phone(String value) {
        return pattern(optional(value, "手机号", 20), PHONE, "手机号格式不正确，应为 11 位手机号");
    }

    public static String email(String value) {
        return pattern(optional(value, "邮箱", 100), EMAIL, "邮箱格式不正确");
    }

    /** 数字范围校验，允许一位小数 */
    public static double decimal(Double value, String label, double min, double max) {
        if (value == null) {
            throw new BusinessException(label + "不能为空");
        }
        if (value < min || value > max) {
            throw new BusinessException(label + "需在 " + trimNumber(min) + " - " + trimNumber(max) + " 之间");
        }
        return value;
    }

    public static int integer(Integer value, String label, int min, int max) {
        if (value == null) {
            throw new BusinessException(label + "不能为空");
        }
        if (value < min || value > max) {
            throw new BusinessException(label + "需在 " + min + " - " + max + " 之间");
        }
        return value;
    }

    public static Long id(Long value, String label) {
        if (value == null || value <= 0) {
            throw new BusinessException("请选择" + label);
        }
        return value;
    }

    private static String trimNumber(double value) {
        return value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
