package com.fitpulse;

import com.fitpulse.model.*;
import com.fitpulse.service.AttendanceManager;
import com.fitpulse.service.GymManager;
import com.fitpulse.service.PaymentManager;
import com.fitpulse.util.AlertSound;
import com.fitpulse.util.InputValidator;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    private static GymManager gymManager;
    private static PaymentManager paymentManager;
    private static AttendanceManager attendanceManager;
    private static InputValidator input;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            gymManager = new GymManager();
            paymentManager = new PaymentManager(gymManager);
            attendanceManager = new AttendanceManager(gymManager);
            input = new InputValidator(sc);
        } catch (Exception e) {
            System.err.println("Failed to initialize FitPulse: " + e.getMessage());
            return;
        }

        printHeader();
        boolean running = true;

        while (running) {
            showMainMenu();
            System.out.print("Select Operation: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> registerNewMember();
                case "2" -> processCheckIn();
                case "3" -> processPayment();
                case "4" -> viewExpirationAlerts();
                case "5" -> {
                    System.out.println("\nThank you for using FitPulse. Goodbye!");
                    running = false;
                }
                case "6" -> editMember(); // extra feature
                default -> System.out.println("\n[!] Invalid choice. Please select 1-5.\n");
            }
        }
        sc.close();
    }

    private static void printHeader() {
        System.out.println("==================================================");
        System.out.println("         " + Config.APP_NAME);
        System.out.println("==================================================");
        System.out.println("  " + Config.APP_TAGLINE);
        System.out.println("==================================================\n");
    }

    private static void showMainMenu() {
        System.out.println("1. Register New Member");
        System.out.println("2. Process Member Check-In (Attendance Verification)");
        System.out.println("3. Process Payment & Monthly Dues");
        System.out.println("4. View Expiring & Overdue Members");
        System.out.println("5. Exit");
        System.out.println("--------------------------------------------------");
        System.out.println("(Extra: type 6 for Edit/Manage Member)");
        System.out.println("(Tip: type 0 or back at any prompt to cancel)");
    }

    private static void registerNewMember() {
        System.out.println("\n========== REGISTER NEW MEMBER ==========");
        System.out.println("(Type 0 or back to cancel and return to menu)\n");

        try {
            String id;
            while (true) {
                id = input.readInput("Enter Member ID (e.g. M005): ");
                if (id == null) {
                    System.out.println("[*] Registration cancelled. Returning to menu.\n");
                    return;
                }
                id = id.toUpperCase();
                if (id.isEmpty()) {
                    System.out.println("[!] Member ID cannot be empty. Try again.\n");
                    continue;
                }
                if (gymManager.findMemberById(id) != null) {
                    System.out.println("[!] Member ID already exists. Try a different ID.\n");
                    continue;
                }
                break;
            }

            String name = input.readRequired("Enter Full Name: ",
                    "[!] Name cannot be empty. Try again.\n");
            if (name == null) {
                System.out.println("[*] Registration cancelled. Returning to menu.\n");
                return;
            }

            String tierChoice;
            while (true) {
                System.out.println("Select Membership Tier:");
                System.out.println("  1. Regular  (P1,500.00)");
                System.out.println("  2. VIP      (P3,000.00 with trainer)");
                System.out.println("  3. Student  (P1,000.00)");
                System.out.println("  0. Cancel");
                tierChoice = input.readInput("Choice: ");
                if (tierChoice == null || tierChoice.equals("0")) {
                    System.out.println("[*] Registration cancelled. Returning to menu.\n");
                    return;
                }
                if (tierChoice.equals("1") || tierChoice.equals("2") || tierChoice.equals("3")) {
                    break;
                }
                System.out.println("[!] Invalid choice. Please enter 1, 2, or 3.\n");
            }

            GymMember newMember = null;
            switch (tierChoice) {
                case "1" -> newMember = new RegularMember(id, name);
                case "2" -> newMember = new VIPMember(id, name, true);
                case "3" -> {
                    String schoolId = input.readRequired("Enter School ID: ",
                            "[!] School ID required for Student tier. Try again.\n");
                    if (schoolId == null) {
                        System.out.println("[*] Registration cancelled. Returning to menu.\n");
                        return;
                    }
                    newMember = new StudentMember(id, name, schoolId);
                }
            }

            newMember.setExpirationDate(LocalDate.now().plusDays(Config.DEFAULT_MEMBERSHIP_DAYS));
            newMember.setStatus("ACTIVE");

            if (gymManager.addMember(newMember)) {
                System.out.println("\n[OK] Member registered successfully!");
                System.out.println("    ID   : " + newMember.getMemberId());
                System.out.println("    Name : " + newMember.getName());
                System.out.println("    Tier : " + newMember.getMembershipTier());
                System.out.printf("    Monthly Dues: P%,.2f%n", newMember.calculateMonthlyDues());
                System.out.println("    Expiration: " + newMember.getExpirationDateFormatted());
            } else {
                System.out.println("[!] Failed to register member.\n");
            }
        } catch (Exception e) {
            System.out.println("[!] Error during registration: " + e.getMessage());
        }
        input.pause();
    }

    private static void processCheckIn() {
        System.out.println("\n========== MEMBER CHECK-IN VERIFICATION ==========");
        System.out.println("(Type 0 or back to cancel and return to menu)\n");

        String id;
        while (true) {
            id = input.readInput("Enter Member ID: ");
            if (id == null) {
                System.out.println("[*] Check-in cancelled. Returning to menu.\n");
                return;
            }
            id = id.toUpperCase();
            if (id.isEmpty()) {
                System.out.println("[!] Member ID cannot be empty. Try again.\n");
                continue;
            }
            break;
        }

        String time;
        while (true) {
            time = input.readInput("Check-in Time (e.g. 10:30 AM): ");
            if (time == null) {
                System.out.println("[*] Check-in cancelled. Returning to menu.\n");
                return;
            }
            if (time.isEmpty()) {
                System.out.println("[!] Time cannot be empty. Try again.\n");
                continue;
            }
            break;
        }

        System.out.println("\n--------------------------------------------------");
        System.out.println("Checking Member Database...");
        System.out.println("--------------------------------------------------");

        GymMember member = gymManager.findMemberById(id);
        if (member == null) {
            System.out.println("[ ] ID Found: NOT FOUND");
            System.out.println("\nCHECK-IN RESULT");
            System.out.println("--------------------------------------------------");
            System.out.println("Status: ACCESS DENIED");
            System.out.println("Reason: Member ID does not exist.");
            System.out.println("==================================================");
            input.pause();
            return;
        }

        member.refreshStatusFromDate();
        boolean offPeak = member.isOffPeak(time);

        System.out.printf("[OK] ID Found: %s (%s - %s Member)%n",
                member.getMemberId(), member.getName(), member.getMembershipTier());
        System.out.printf("[OK] Subscription Status: %s%n", member.getStatus());
        System.out.printf("[OK] Time Verification: %s %s%n",
                time, offPeak ? "(Off-Peak Hour Detected)" : "(Peak Hour)");

        Attendance att = attendanceManager.processCheckIn(id, time);

        System.out.println("\nCHECK-IN RESULT");
        System.out.println("--------------------------------------------------");
        System.out.println("Status: " + (att.isGranted() ? "ACCESS GRANTED" : "ACCESS DENIED"));
        AlertSound.beepForStatus(member.getStatus());

        if (att.isGranted()) {
            System.out.println("Welcome back, " + member.getName() + "!");
            if (offPeak) {
                System.out.println("\n* NOTE: 10% Off-Peak Discount applied to your next renewal!");
            }
        } else {
            System.out.println("ACCESS DENIED - Membership is " + member.getStatus());
        }
        System.out.println("==================================================");
        input.pause();
    }


    private static void processPayment() {
        System.out.println("\n========== PROCESS PAYMENT & MONTHLY DUES ==========");
        System.out.println("(Type 0 or back to cancel and return to menu)\n");

        String id;
        while (true) {
            id = input.readInput("Enter Member ID: ");
            if (id == null) {
                System.out.println("[*] Payment cancelled. Returning to menu.\n");
                return;
            }
            id = id.toUpperCase();
            if (id.isEmpty()) {
                System.out.println("[!] Member ID cannot be empty. Try again.\n");
                continue;
            }
            if (gymManager.findMemberById(id) == null) {
                System.out.println("[!] Member not found. Try another ID or type 0 to cancel.\n");
                continue;
            }
            break;
        }

        GymMember member = gymManager.findMemberById(id);
        double baseFee = member.calculateMonthlyDues();
        System.out.printf("Member: %s (%s)%n", member.getName(), member.getMembershipTier());
        System.out.printf("Base Monthly Fee: P%,.2f%n", baseFee);

        String time;
        while (true) {
            time = input.readInput("Enter Check-in Time for discount check (e.g. 09:15 AM): ");
            if (time == null) {
                System.out.println("[*] Payment cancelled. Returning to menu.\n");
                return;
            }
            if (time.isEmpty()) {
                System.out.println("[!] Time cannot be empty. Try again.\n");
                continue;
            }
            break;
        }

        double discount = member.applyOffPeakDiscount(baseFee, time);
        double total = baseFee - discount;
        if (discount > 0) {
            System.out.printf("Off-Peak Discount Applied: -P%,.2f%n", discount);
        }
        System.out.printf("Total Amount Due: P%,.2f%n", total);

        Double cash = input.readAmount("Enter Cash Payment: P");
        if (cash == null) {
            System.out.println("[*] Payment cancelled. Returning to menu.\n");
            return;
        }

        Payment payment = paymentManager.processPayment(id, cash, time);
        if (payment == null) {
            System.out.printf("[!] Insufficient payment. Total dues: P%,.2f%n", total);
        } else {
            System.out.println("\n" + payment.toReceipt());
        }
        input.pause();
    }

    private static void viewExpirationAlerts() {
        System.out.println("\n========== SYSTEM EXPIRATION & DUES ALERTS ==========");
        System.out.println("--------------------------------------------------");
        System.out.printf("%-6s | %-15s | %-8s | %-12s | %s%n",
                "ID", "Name", "Tier", "Expiration", "Status");
        System.out.println("--------------------------------------------------");

        int expiredCount = 0;
        int dueSoonCount = 0;

        for (GymMember m : gymManager.getAllMembers()) {
            System.out.println(m.toString());
            if ("EXPIRED".equalsIgnoreCase(m.getStatus())) expiredCount++;
            if ("DUE SOON".equalsIgnoreCase(m.getStatus())) dueSoonCount++;
        }

        System.out.println("--------------------------------------------------");
        System.out.println("[!] Total Expired Members: " + expiredCount);
        System.out.println("[!] Members Due for Renewal: " + dueSoonCount);
        System.out.println("==================================================");
        if (expiredCount > 0) AlertSound.beep(3);
        else if (dueSoonCount > 0) AlertSound.beep(2);
        input.pause();
    }


    private static void editMember() {
        System.out.println("\n========== EDIT / MANAGE MEMBER ==========");
        System.out.println("(Type 0 or back to cancel and return to menu)\n");

        String id;
        while (true) {
            id = input.readInput("Enter Member ID to edit: ");
            if (id == null) {
                System.out.println("[*] Edit cancelled. Returning to menu.\n");
                return;
            }
            id = id.toUpperCase();
            if (id.isEmpty()) {
                System.out.println("[!] Member ID cannot be empty. Try again.\n");
                continue;
            }
            if (gymManager.findMemberById(id) == null) {
                System.out.println("[!] Member not found. Try another ID or type 0 to cancel.\n");
                continue;
            }
            break;
        }

        GymMember member = gymManager.findMemberById(id);
        System.out.println("\nCurrent member info:");
        System.out.println("  ID     : " + member.getMemberId());
        System.out.println("  Name   : " + member.getName());
        System.out.println("  Tier   : " + member.getMembershipTier());
        System.out.println("  Status : " + member.getStatus());
        System.out.println("  Expiry : " + member.getExpirationDateFormatted());
        System.out.println();

        while (true) {
            System.out.println("What do you want to do?");
            System.out.println("  1. Change Name");
            System.out.println("  2. Change Status (ACTIVE / EXPIRED / DUE SOON)");
            System.out.println("  3. Delete Member");
            System.out.println("  0. Back to Main Menu");
            String action = input.readInput("Choice: ");

            if (action == null || action.equals("0")) {
                System.out.println("[*] Returning to main menu.\n");
                return;
            }

            switch (action) {
                case "1" -> {
                    String newName = input.readInput("Enter new name: ");
                    if (newName == null) {
                        System.out.println("[*] Cancelled.\n");
                        continue;
                    }
                    if (newName.isEmpty()) {
                        System.out.println("[!] Name cannot be empty.\n");
                        continue;
                    }
                    if (gymManager.updateMemberName(id, newName)) {
                        System.out.println("[OK] Name updated to: " + newName + "\n");
                    } else {
                        System.out.println("[!] Failed to update name.\n");
                    }
                }
                case "2" -> {
                    System.out.println("  1. ACTIVE");
                    System.out.println("  2. EXPIRED");
                    System.out.println("  3. DUE SOON");
                    String statusChoice = input.readInput("Select status: ");
                    if (statusChoice == null) {
                        System.out.println("[*] Cancelled.\n");
                        continue;
                    }
                    String newStatus = switch (statusChoice) {
                        case "1" -> "ACTIVE";
                        case "2" -> "EXPIRED";
                        case "3" -> "DUE SOON";
                        default -> null;
                    };
                    if (newStatus == null) {
                        System.out.println("[!] Invalid status choice.\n");
                        continue;
                    }
                    if (gymManager.updateMemberStatus(id, newStatus)) {
                        System.out.println("[OK] Status updated to: " + newStatus + "\n");
                    } else {
                        System.out.println("[!] Failed to update status.\n");
                    }
                }
                case "3" -> {
                    System.out.print("Are you sure you want to DELETE this member? (yes/no): ");
                    String confirm = sc.nextLine().trim().toLowerCase();
                    if (confirm.equals("yes") || confirm.equals("y")) {
                        if (gymManager.deleteMember(id)) {
                           System.out.println("[OK] Status updated to: " + newStatus
                               " (expiration set to " + member.getExpirationDateFormatted() + ")\n");
                        AlertSound.beepForStatus(newStatus);
                            input.pause();
                            return;
                        } else {
                            System.out.println("[!] Failed to delete member.\n");
                        }
                    } else {
                        System.out.println("[*] Delete cancelled.\n");
                    }
                }
                default -> System.out.println("[!] Invalid choice. Please select 0-3.\n");
            }
        }
    }
}
