package com.example;

import java.time.ZoneId;
import java.time.ZoneOffset;

public class TimezoneUtil {

    public static ZoneId parseTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return ZoneOffset.UTC;
        }

        if ("UTC".equals(timezone)) {
            return ZoneOffset.UTC;
        }

        if (timezone.startsWith("UTC")) {
            String offset = timezone.substring(3);
            return ZoneOffset.of(offset);
        }

        return ZoneId.of(timezone);
    }
}