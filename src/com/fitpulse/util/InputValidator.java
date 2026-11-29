package com.fitpulse.util;

import java.util.Scanner;

public class InputValidator {

    private final Scanner sc;

    public InputValidator(Scanner sc) {
        this.sc = sc;
    }

    public boolean isCancel(String input) {
        if (input == null) return true;
        String lower = input.trim().toLowerCase();
        return lower.equals("0") || lower.equals("back") || lower.equals("cancel");
    }

    /**
     * Read a line. Returns null if user cancels.
     */
    public String readInput(String prompt) {
        System.out.print(prompt);
        String input = sc.nextLine().trim();
        if (isCancel(input)) return null;
        return input;
    }

    public String readRequired(String prompt, String emptyMessage) {
        while (true) {
            String value = readInput(prompt);
            if (value == null) return null;
            if (value.isEmpty()) {
                System.out.println(emptyMessage);
                continue;
            }
            return value;
        }
    }

    public Double readAmount(String prompt) {
        while (true) {
            String line = readInput(prompt);
            if (line == null) return null;
            try {
                double amount = Double.parseDouble(line.replace(",", ""));
                if (amount < 0) {
                    System.out.println("[!] Amount cannot be negative. Try again.\n");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid number. Please enter a number (or 0 to cancel).\n");
            }
        }
    }

    public void pause() {
        System.out.print("\nPress Enter to return to Main Menu...");
        sc.nextLine();
        System.out.println();
    }
}
