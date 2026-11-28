package com.fitpulse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Payment {

    private String memberId;
    private String memberName;
    private double baseFee;
    private double discount;
    private double totalDues;
    private double cashPaid;
    private double change;
    private LocalDateTime paidAt;
    private String newExpiration;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Payment(String memberId, String memberName,
                   double baseFee, double discount,
                   double totalDues, double cashPaid, double change,
                   String newExpiration) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.baseFee = baseFee;
        this.discount = discount;
        this.totalDues = totalDues;
        this.cashPaid = cashPaid;
        this.change = change;
        this.paidAt = LocalDateTime.now();
        this.newExpiration = newExpiration;
    }

    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public double getBaseFee() { return baseFee; }
    public double getDiscount() { return discount; }
    public double getTotalDues() { return totalDues; }
    public double getCashPaid() { return cashPaid; }
    public double getChange() { return change; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public String getNewExpiration() { return newExpiration; }

    public String toReceipt() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("==================================================\n");
        receipt.append("           FITPULSE PAYMENT RECEIPT\n");
        receipt.append("==================================================\n\n");
        receipt.append(String.format("Member ID     : %s%n", memberId));
        receipt.append(String.format("Member Name   : %s%n", memberName));
        receipt.append(String.format("Base Fee      : P%,.2f%n", baseFee));
        if (discount > 0) {
            receipt.append(String.format("Discount      : -P%,.2f (10%% Off-Peak Discount)%n", discount));
        } else {
            receipt.append("Discount      : P0.00\n");
        }
        receipt.append("--------------------------------------------------\n");
        receipt.append(String.format("Total Dues    : P%,.2f%n", totalDues));
        receipt.append(String.format("Payment Cash  : P%,.2f%n", cashPaid));
        receipt.append(String.format("Change        : P%,.2f%n", change));
        receipt.append("--------------------------------------------------\n");
        receipt.append("[OK] Payment Successful!\n");
        receipt.append("New Expiration Date: " + newExpiration + "\n");
        receipt.append("==================================================\n");
        return receipt.toString();
    }

    @Override
    public String toString() {
        return String.format("%s | %s | P%.2f | %s",
                memberId, memberName, totalDues, paidAt.format(FMT));
    }
}
