package com.fitpulse.model;

import com.fitpulse.Config;

public class VIPMember extends GymMember {

    private boolean hasPersonalTrainer;
    private double vipSurcharge;
    private double baseFee;

    public VIPMember(String memberId, String name) {
        super(memberId, name, "VIP");
        this.baseFee = Config.FEE_VIP_BASE;
        this.vipSurcharge = Config.FEE_VIP_TRAINER;
        this.hasPersonalTrainer = true;
    }

    public VIPMember(String memberId, String name, boolean hasPersonalTrainer) {
        super(memberId, name, "VIP");
        this.baseFee = Config.FEE_VIP_BASE;
        this.vipSurcharge = Config.FEE_VIP_TRAINER;
        this.hasPersonalTrainer = hasPersonalTrainer;
    }

    @Override
    public double calculateMonthlyDues() {
        double total = baseFee;
        if (hasPersonalTrainer) total += vipSurcharge;
        return total;
    }

    @Override
    public String checkIn(String checkInTime) {
        String result = super.checkIn(checkInTime);
        if (result.contains("GRANTED")) {
            return result + " - VIP Priority Access";
        }
        return result;
    }

    public boolean isHasPersonalTrainer() { return hasPersonalTrainer; }
    public void setHasPersonalTrainer(boolean hasPersonalTrainer) {
        this.hasPersonalTrainer = hasPersonalTrainer;
    }
    public double getVipSurcharge() { return vipSurcharge; }
    public double getBaseFee() { return baseFee; }
}
