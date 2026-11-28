package com.fitpulse.model;

import com.fitpulse.Config;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public abstract class GymMember {

    private String memberId;
    private String name;
    private String status;
    private double balance;
    private String membershipTier;
    private LocalDate expirationDate;

    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy");

    public GymMember(String memberId, String name, String membershipTier) {
        this.memberId = memberId != null ? memberId.trim().toUpperCase() : "";
        this.name = name != null ? name.trim() : "";
        this.membershipTier = membershipTier;
        this.status = "ACTIVE";
        this.balance = 0.0;
        this.expirationDate = LocalDate.now().plusDays(Config.DEFAULT_MEMBERSHIP_DAYS);
    }

    public abstract double calculateMonthlyDues();

    public String checkIn(String checkInTime) {
        refreshStatusFromDate();
        if (!"ACTIVE".equalsIgnoreCase(this.status)) {
            return "ACCESS DENIED - Membership is " + this.status;
        }
        return "ACCESS GRANTED";
    }

    public double applyOffPeakDiscount(double fee, String checkInTime) {
        if (isOffPeak(checkInTime)) {
            return fee * Config.OFF_PEAK_DISCOUNT_RATE;
        }
        return 0.0;
    }

    public boolean isOffPeak(String time) {
        if (time == null || time.trim().isEmpty()) return false;
        try {
            String cleaned = time.trim().toUpperCase();
            String[] parts = cleaned.split("\\s+");
            String[] hm = parts[0].split(":");
            int hour = Integer.parseInt(hm[0]);
            String ampm = parts.length > 1 ? parts[1] : "";
            if (ampm.startsWith("PM") && hour != 12) hour += 12;
            else if (ampm.startsWith("AM") && hour == 12) hour = 0;
            return hour < Config.OFF_PEAK_BEFORE_HOUR || hour >= Config.OFF_PEAK_FROM_HOUR;
        } catch (Exception e) {
            return false;
        }
    }

    public void refreshStatusFromDate() {
        if (expirationDate == null) {
            this.status = "EXPIRED";
            return;
        }
        LocalDate today = LocalDate.now();
        if (expirationDate.isBefore(today)) {
            this.status = "EXPIRED";
        } else if (expirationDate.isBefore(today.plusDays(Config.DUE_SOON_DAYS))) {
            this.status = "DUE SOON";
        } else {
            this.status = "ACTIVE";
        }
    }

    public void extendMembershipOneMonth() {
        LocalDate base = LocalDate.now();
        if (expirationDate != null && expirationDate.isAfter(base)) {
            base = expirationDate;
        }
        this.expirationDate = base.plusMonths(1);
        this.status = "ACTIVE";
        this.balance = 0.0;
    }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) {
        this.memberId = memberId != null ? memberId.trim().toUpperCase() : "";
    }
    public String getName() { return name; }
    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = Math.max(0.0, balance); }
    public String getMembershipTier() { return membershipTier; }
    public void setMembershipTier(String membershipTier) { this.membershipTier = membershipTier; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
        refreshStatusFromDate();
    }
    public void setExpirationDate(String displayDate) {
        if (displayDate == null || displayDate.trim().isEmpty()
                || "Not Set".equalsIgnoreCase(displayDate)) {
            this.expirationDate = null;
            this.status = "EXPIRED";
            return;
        }
        try {
            String d = displayDate.trim();
            if (d.matches("\\d{4}-\\d{2}-\\d{2}")) {
                this.expirationDate = LocalDate.parse(d);
            } else {
                this.expirationDate = LocalDate.parse(d, DISPLAY_FMT);
            }
            refreshStatusFromDate();
        } catch (DateTimeParseException e) {
            System.err.println("[!] Could not parse date: " + displayDate);
        }
    }
    public String getExpirationDateFormatted() {
        if (expirationDate == null) return "Not Set";
        return expirationDate.format(DISPLAY_FMT);
    }

    @Override
    public String toString() {
        String displayName = name.length() > 15 ? name.substring(0, 12) + "..." : name;
        return String.format("%-6s | %-15s | %-8s | %-12s | %s",
                memberId, displayName, membershipTier, getExpirationDateFormatted(), status);
    }
}
