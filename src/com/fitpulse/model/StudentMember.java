package com.fitpulse.model;

import com.fitpulse.Config;

public class StudentMember extends GymMember {

    private double monthlyFee;
    private String schoolId;

    public StudentMember(String memberId, String name, String schoolId) {
        super(memberId, name, "Student");
        this.monthlyFee = Config.FEE_STUDENT;
        this.schoolId = schoolId != null ? schoolId.trim() : "";
    }

    @Override
    public double calculateMonthlyDues() {
        return monthlyFee;
    }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) {
        this.schoolId = schoolId != null ? schoolId.trim() : "";
    }
    public double getMonthlyFee() { return monthlyFee; }
}
