package com.example.wellnessassistant;

import java.util.Random;

public class CaptchaUtil {

    private static final Random random = new Random();

    public static String generateCaptcha() {
        // To generate random 3 digit CAPTCHA like numbers
        int n = 100 + random.nextInt(900);
        return String.valueOf(n);
    }
}
