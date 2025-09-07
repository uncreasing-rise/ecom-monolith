package com.example.ecommercecore.util;

public final class RedisKeys {
    private RedisKeys() {}
    public static String loginFailEmail(String email) { return "auth:fail:email:" + email.toLowerCase(); }
    public static String loginFailIp(String ip) { return "auth:fail:ip:" + ip; }
    public static String rtAllow(String jti) { return "auth:rt:allow:" + jti; }   // refresh token allowlist
    public static String atBlacklist(String jti) { return "auth:at:blacklist:" + jti; } // access blacklist (optional)
}
