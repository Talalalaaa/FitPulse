package com.fitpulse;

public final class Config {

    private Config() {}

    public static final String APP_NAME = "FITPULSE GYM MANAGEMENT SYSTEM";
    public static final String APP_TAGLINE = "Empowering Fitness, Simplifying Management.";

    public static final String DB_URL = "jdbc:sqlite:fitpulse.db";

  
    public static final double FEE_REGULAR = 1500.00;
    public static final double FEE_VIP_BASE = 2500.00;
    public static final double FEE_VIP_TRAINER = 500.00;
    public static final double FEE_STUDENT = 1000.00;

    
    public static final double OFF_PEAK_DISCOUNT_RATE = 0.10;

 
    public static final int OFF_PEAK_BEFORE_HOUR = 10;
    public static final int OFF_PEAK_FROM_HOUR = 20;
    public static final int DUE_SOON_DAYS = 7;

    public static final int DEFAULT_MEMBERSHIP_DAYS = 30;
}
