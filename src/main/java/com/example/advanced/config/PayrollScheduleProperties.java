package com.example.advanced.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "payroll.schedule")
public class PayrollScheduleProperties {

    private final AutoGenerate autoGenerate = new AutoGenerate();
    private final ApprovalReminder approvalReminder = new ApprovalReminder();

    public AutoGenerate getAutoGenerate() {
        return autoGenerate;
    }

    public ApprovalReminder getApprovalReminder() {
        return approvalReminder;
    }

    public static class AutoGenerate {
        private boolean enabled = false;
        private String cron = "0 0 6 1 * *";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getCron() {
            return cron;
        }

        public void setCron(String cron) {
            this.cron = cron;
        }
    }

    public static class ApprovalReminder {
        private boolean enabled = true;
        private String cron = "0 0 8 * * MON-FRI";
        private int pendingDaysThreshold = 3;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getCron() {
            return cron;
        }

        public void setCron(String cron) {
            this.cron = cron;
        }

        public int getPendingDaysThreshold() {
            return pendingDaysThreshold;
        }

        public void setPendingDaysThreshold(int pendingDaysThreshold) {
            this.pendingDaysThreshold = pendingDaysThreshold;
        }
    }
}
