package com.rewardpoint.system.application.command;

public record AuthRequestMetadata(String userAgent, String ipAddress) {

    public static AuthRequestMetadata of(String userAgent, String ipAddress) {
        return new AuthRequestMetadata(truncate(userAgent, 512), truncate(ipAddress, 64));
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
