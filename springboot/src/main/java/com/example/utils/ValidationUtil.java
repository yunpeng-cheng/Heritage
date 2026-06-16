package com.example.utils;

import java.util.regex.Pattern;

public class ValidationUtil {

    // 用户名验证规则：4-20位字母、数字、下划线，不能以数字开头
    private static final String USERNAME_REGEX = "^[a-zA-Z_][a-zA-Z0-9_]{3,19}$";
    
    // 密码验证规则：8-16位，包含字母和数字
    private static final String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,16}$";
    
    // 手机号验证规则：中国大陆手机号
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    
    // 姓名验证规则：2-20位中文、英文或数字
    private static final String NAME_REGEX = "^[\\u4e00-\\u9fa5a-zA-Z0-9]{2,20}$";
    
    /**
     * 验证用户名
     * @param username 用户名
     * @return 是否符合规则
     */
    public static boolean validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(USERNAME_REGEX, username);
    }
    
    /**
     * 验证密码
     * @param password 密码
     * @return 是否符合规则
     */
    public static boolean validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(PASSWORD_REGEX, password);
    }
    
    /**
     * 验证手机号
     * @param phone 手机号
     * @return 是否符合规则
     */
    public static boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(PHONE_REGEX, phone);
    }
    
    /**
     * 验证姓名
     * @param name 姓名
     * @return 是否符合规则
     */
    public static boolean validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(NAME_REGEX, name);
    }

}
