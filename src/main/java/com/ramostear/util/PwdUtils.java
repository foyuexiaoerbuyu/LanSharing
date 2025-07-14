package com.ramostear.util;

import cn.hutool.crypto.digest.BCrypt;

public class PwdUtils {
    public static String hashpw(String pwd) {

        return BCrypt.hashpw("324234");
    }

    public static boolean checkpw(String plaintext, String hashed) {
        return BCrypt.checkpw(plaintext, hashed);

    }
}
