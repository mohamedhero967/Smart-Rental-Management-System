package com.srms.backend.patterns.singleton;

public class AppConfig {
    private static AppConfig instance;
    private String systemName = "Smart Rental System v1.0";

    private AppConfig() {} // الـ Constructor خاص عشان محدش يعمل New

    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }
    public String getSystemName() { return systemName; }

}