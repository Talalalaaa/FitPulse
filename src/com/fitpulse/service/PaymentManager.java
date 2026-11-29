package com.fitpulse.service;

import com.fitpulse.model.GymMember;
import com.fitpulse.model.Payment;

public class PaymentManager {

    private final GymManager gymManager;

    public PaymentManager(GymManager gymManager) {
        this.gymManager = gymManager;
    }

    public Payment processPayment(String memberId, double cashPaid, String checkInTimeForDiscount) {
        GymMember member = gymManager.findMemberById(memberId);
        if (member == null) {
            return null;
        }

        double baseFee = member.calculateMonthlyDues();
        double discount = member.applyOffPeakDiscount(baseFee, checkInTimeForDiscount);
        double totalDues = baseFee - discount;

        if (cashPaid < totalDues) {
            return null; 
        }

        double change = cashPaid - totalDues;
        member.extendMembershipOneMonth();
        gymManager.saveMember(member);

        return new Payment(
                member.getMemberId(),
                member.getName(),
                baseFee,
                discount,
                totalDues,
                cashPaid,
                change,
                member.getExpirationDateFormatted()
        );
    }

    public double calculateTotalDue(GymMember member, String checkInTime) {
        double base = member.calculateMonthlyDues();
        double discount = member.applyOffPeakDiscount(base, checkInTime);
        return base - discount;
    }
}
