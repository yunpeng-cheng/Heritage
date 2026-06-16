package com.example.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class PhoneAuthUtil {

    // 存储验证码的内存Map，key为手机号，value为验证码
    private static Map<String, String> verifyCodeMap = new HashMap<>();

    /*** 生成6位随机验证码 */
    private static String generateVerifyCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
    /** 发送验证码（模拟） */
    public static String sendVerifyCode(String phone) {
        String code = generateVerifyCode();
        verifyCodeMap.put(phone, code);
        // 在控制台打印验证码，模拟发送短信
        System.out.println("【模拟短信】验证码：" + code + "，请在5分钟内使用，请勿泄露给他人。");
        return code;
    }

    /*** 验证验证码 */
    public static boolean verifyCode(String phone, String code) {
        String storedCode = verifyCodeMap.get(phone);
        if (storedCode == null) {
            System.out.println("验证码不存在或已过期");
            return false;
        }
        if (storedCode.equals(code)) {
            // 验证成功后移除验证码
            verifyCodeMap.remove(phone);
            System.out.println("验证码验证成功");
            return true;
        } else {
            System.out.println("验证码错误");
            return false;
        }
    }





}
