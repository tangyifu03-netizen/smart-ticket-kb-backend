package com.tangyifu.ticketkb.dto;

public record CaptchaResponse(String key, String code, Integer expireSeconds) {
}
