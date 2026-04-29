package com.example.bike.util;

import com.example.bike.entity.PricingRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class PricingCalculator {

    public BigDecimal calculatePrice(PricingRule rule, LocalDateTime startTime, LocalDateTime endTime) {
        if (rule == null || startTime == null || endTime == null) {
            return BigDecimal.ZERO;
        }

        long minutes = ChronoUnit.MINUTES.between(startTime, endTime);
        
        if (minutes <= 0) {
            return BigDecimal.ZERO;
        }

        if (rule.getFreeDuration() != null && minutes <= rule.getFreeDuration()) {
            return BigDecimal.ZERO;
        }

        minutes = minutes - (rule.getFreeDuration() != null ? rule.getFreeDuration() : 0);

        BigDecimal basePrice = rule.getBasePrice() != null ? rule.getBasePrice() : BigDecimal.ZERO;
        int baseDuration = rule.getBaseDuration() != null ? rule.getBaseDuration() : 30;
        BigDecimal unitPrice = rule.getUnitPrice() != null ? rule.getUnitPrice() : new BigDecimal("0.5");
        BigDecimal maxDailyPrice = rule.getMaxDailyPrice() != null ? rule.getMaxDailyPrice() : new BigDecimal("100");

        BigDecimal totalPrice = basePrice;

        if (minutes > baseDuration) {
            long extraMinutes = minutes - baseDuration;
            long unitCount = (extraMinutes + 29) / 30;
            BigDecimal extraPrice = unitPrice.multiply(BigDecimal.valueOf(unitCount));
            totalPrice = totalPrice.add(extraPrice);
        }

        if (totalPrice.compareTo(maxDailyPrice) > 0) {
            totalPrice = maxDailyPrice;
        }

        return totalPrice.setScale(2, RoundingMode.HALF_UP);
    }

    public long calculateDuration(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(startTime, endTime);
    }

    public String formatDuration(long minutes) {
        if (minutes < 60) {
            return minutes + "分钟";
        } else if (minutes < 1440) {
            long hours = minutes / 60;
            long remainingMinutes = minutes % 60;
            if (remainingMinutes == 0) {
                return hours + "小时";
            }
            return hours + "小时" + remainingMinutes + "分钟";
        } else {
            long days = minutes / 1440;
            long remainingMinutes = minutes % 1440;
            long hours = remainingMinutes / 60;
            if (hours == 0) {
                return days + "天";
            }
            return days + "天" + hours + "小时";
        }
    }
}
