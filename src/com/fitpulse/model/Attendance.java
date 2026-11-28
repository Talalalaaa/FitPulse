package com.fitpulse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Attendance {

    private String memberId;
    private String memberName;
    private String checkInTime;
    private boolean granted;
    private boolean offPeak;
    private LocalDateTime recordedAt;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Attendance(String memberId, String memberName,
                      String checkInTime, boolean granted, boolean offPeak) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.checkInTime = checkInTime;
        this.granted = granted;
        this.offPeak = offPeak;
        this.recordedAt = LocalDateTime.now();
    }

    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getCheckInTime() { return checkInTime; }
    public boolean isGranted() { return granted; }
    public boolean isOffPeak() { return offPeak; }
    public LocalDateTime getRecordedAt() { return recordedAt; }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s | %s",
                memberId,
                memberName,
                checkInTime,
                granted ? "GRANTED" : "DENIED",
                recordedAt.format(FMT));
    }
}
