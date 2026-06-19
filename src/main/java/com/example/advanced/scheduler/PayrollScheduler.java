package com.example.advanced.scheduler;

import com.example.advanced.config.PayrollScheduleProperties;
import com.example.advanced.dto.PayrollGenerateRequest;
import com.example.advanced.entity.PayrollRun;
import com.example.advanced.entity.PayrollRunStatus;
import com.example.advanced.exception.DuplicateResourceException;
import com.example.advanced.repository.PayrollRunRepository;
import com.example.advanced.service.PayrollService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Cron-based payroll automation.
 * Auto-generate creates staging entries; ADMIN must still approve to issue payslips.
 */
@Component
public class PayrollScheduler {

    private static final Logger log = LoggerFactory.getLogger(PayrollScheduler.class);

    private final PayrollService payrollService;
    private final PayrollRunRepository payrollRunRepository;
    private final PayrollScheduleProperties scheduleProperties;

    public PayrollScheduler(
            PayrollService payrollService,
            PayrollRunRepository payrollRunRepository,
            PayrollScheduleProperties scheduleProperties) {
        this.payrollService = payrollService;
        this.payrollRunRepository = payrollRunRepository;
        this.scheduleProperties = scheduleProperties;
    }

    /** Generates payroll for the previous calendar month when enabled. */
    @Scheduled(cron = "${payroll.schedule.auto-generate.cron:0 0 6 1 * *}")
    public void autoGenerateMonthlyPayroll() {
        if (!scheduleProperties.getAutoGenerate().isEnabled()) {
            return;
        }

        LocalDate previousMonth = LocalDate.now().minusMonths(1);
        int month = previousMonth.getMonthValue();
        int year = previousMonth.getYear();

        if (payrollRunRepository.existsByMonthAndYear(month, year)) {
            log.info("Scheduled payroll generation skipped — run already exists for {}/{}", month, year);
            return;
        }

        try {
            PayrollGenerateRequest request = new PayrollGenerateRequest();
            request.setMonth(month);
            request.setYear(year);
            var result = payrollService.generatePayroll(request);
            log.info("Scheduled payroll generated for {}/{} — run id={}, employees={}",
                    month, year, result.getId(), result.getEmployeeCount());
        } catch (DuplicateResourceException ex) {
            log.warn("Scheduled payroll generation skipped: {}", ex.getMessage());
        } catch (Exception ex) {
            log.error("Scheduled payroll generation failed for {}/{}", month, year, ex);
        }
    }

    /** Logs a reminder when GENERATED runs sit unapproved past the configured threshold. */
    @Scheduled(cron = "${payroll.schedule.approval-reminder.cron:0 0 8 * * MON-FRI}")
    public void remindPendingPayrollApproval() {
        if (!scheduleProperties.getApprovalReminder().isEnabled()) {
            return;
        }

        int thresholdDays = scheduleProperties.getApprovalReminder().getPendingDaysThreshold();
        LocalDateTime cutoff = LocalDateTime.now().minus(thresholdDays, ChronoUnit.DAYS);

        List<PayrollRun> pendingRuns = payrollRunRepository.findByStatusAndCreatedAtBefore(
                PayrollRunStatus.GENERATED, cutoff);

        for (PayrollRun run : pendingRuns) {
            log.warn("Payroll approval pending: run id={} for {}/{} created at {} — awaiting ADMIN approval",
                    run.getId(), run.getMonth(), run.getYear(), run.getCreatedAt());
        }

        if (!pendingRuns.isEmpty()) {
            log.info("Approval reminder: {} payroll run(s) pending beyond {} day(s)",
                    pendingRuns.size(), thresholdDays);
        }
    }
}
