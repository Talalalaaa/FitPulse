package com.fitpulse.model;

import com.fitpulse.Config;

public class RegularMember extends GymMember {

    private double monthlyFee;

    public RegularMember(String memberId, String name) {
        super(memberId, name, "Regular");
        this.monthlyFee = Config.FEE_REGULAR;
    }

    public RegularMember(String memberId, String name, double monthlyFee) {
        super(memberId, name, "Regular");
        this.monthlyFee = monthlyFee > 0 ? monthlyFee : Config.FEE_REGULAR;
    }

    @Override
    public double calculateMonthlyDues() {
        return monthlyFee;
    }

    @Override
    public String checkIn(String checkInTime) {
        String result = super.checkIn(checkInTime);
        if (result.contains("GRANTED") && isOffPeak(checkInTime)) {
            return result + " (Off-Peak Hour Detected)";
        }
        return result;
    }

    public double getMonthlyFee() { return monthlyFee; }
    public void setMonthlyFee(double monthlyFee) {
        this.monthlyFee = monthlyFee > 0 ? monthlyFee : this.monthlyFee;
    }
}
