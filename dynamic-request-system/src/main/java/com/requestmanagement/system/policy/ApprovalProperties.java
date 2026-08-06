package com.requestmanagement.system.policy;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;


@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "approval-policy")
public class ApprovalProperties {

    private final Leave leave = new Leave();
    private final Expense expense = new Expense();

    @Getter
    @Setter
    public static class Leave {

        private int annualLeaveHrThresholdDays = 3;
    }

    @Getter
    @Setter
    public static class Expense {

        private BigDecimal mealFinanceThreshold = new BigDecimal("2000");
    }
}
