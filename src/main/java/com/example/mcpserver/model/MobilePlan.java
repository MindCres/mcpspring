package com.example.mcpserver.model;

import java.util.List;

/**
 * Mobile Plan record representing Singtel mobile plans.
 */
public record MobilePlan(
        String id,
        String name,
        String category,
        double monthlyPrice,
        String dataAllowance,
        String talkTime,
        String sms,
        List<String> features,
        int contractMonths,
        boolean is5GEnabled
) {
    public String toFormattedString() {
        return String.format(
                "%s (%s) - $%.2f/month | Data: %s | Talk: %s | SMS: %s | Contract: %d months | %s | Features: %s",
                name, category, monthlyPrice, dataAllowance, talkTime, sms,
                contractMonths,
                is5GEnabled ? "5G Enabled" : "4G",
                String.join(", ", features)
        );
    }
}
