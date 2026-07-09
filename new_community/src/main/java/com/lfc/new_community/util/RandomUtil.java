package com.lfc.new_community.util;

import cn.hutool.core.util.IdUtil;

import java.security.SecureRandom;

public class RandomUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final char[] NUMBERS = "0123456789".toCharArray();

    public static String generateCaptcha() {
        return randomNumbers(6);
    }

    public static String randomNumbers(int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            sb.append(NUMBERS[SECURE_RANDOM.nextInt(NUMBERS.length)]);
        }
        return sb.toString();
    }

    public static String generateUuid() {
        return IdUtil.fastSimpleUUID();
    }

    public static String generatePassword() {
        return cn.hutool.core.util.RandomUtil.randomString(8);
    }

    public static String generateTempCode() {
        String uuid = IdUtil.fastSimpleUUID();
        String random = randomNumbers(6);
        return (uuid + random).substring(0, 16);
    }
}
