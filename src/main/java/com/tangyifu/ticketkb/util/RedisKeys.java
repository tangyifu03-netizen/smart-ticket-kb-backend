package com.tangyifu.ticketkb.util;

public class RedisKeys {
    private RedisKeys() {
    }

    public static String captcha(String key) {
        return "captcha:" + key;
    }

    public static String hotArticle(Long articleId) {
        return "hot:article:" + articleId;
    }

    public static String rateLimit(String ip) {
        return "rate:api:" + ip;
    }
}
