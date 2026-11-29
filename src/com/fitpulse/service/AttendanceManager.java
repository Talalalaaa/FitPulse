package com.fitpulse.service;

import com.fitpulse.database.DatabaseManager;
import com.fitpulse.model.Attendance;
import com.fitpulse.model.GymMember;

public class AttendanceManager {

    private final GymManager gymManager;

    public AttendanceManager(GymManager gymManager) {
        this.gymManager = gymManager;
    }


    public Attendance processCheckIn(String memberId, String checkInTime) {
        GymMember member = gymManager.findMemberById(memberId);
        if (member == null) {
            return new Attendance(memberId, "UNKNOWN", checkInTime, false, false);
        }

        member.refreshStatusFromDate();
        boolean offPeak = member.isOffPeak(checkInTime);
        String result = member.checkIn(checkInTime);
        boolean granted = result.contains("GRANTED");

        if (granted) {
            gymManager.incrementCheckIns();
            DatabaseManager.logCheckIn(member.getMemberId(), checkInTime);
            gymManager.saveMember(member);
        }

        return new Attendance(
                member.getMemberId(),
                member.getName(),
                checkInTime,
                granted,
                offPeak
        );
    }
}
