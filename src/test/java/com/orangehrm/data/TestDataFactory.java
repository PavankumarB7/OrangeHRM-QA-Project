package com.orangehrm.data;

public final class TestDataFactory {

    private static final String[] FIRST_NAMES = {"Kiran", "Ravi", "Anita", "Meera", "Arjun", "Priya"};
    private static final String[] LAST_NAMES = {"Rathod", "Sharma", "Reddy", "Naidu", "Patel", "Iyer"};

    // Only static helpers here, so nobody needs to create an object of this class
    private TestDataFactory() {
    }

    // 4–6 random digits
    public static String generateUniqueNumber() {
        int digits = (int) (Math.random() * 3) + 4;
        int min = (int) Math.pow(10, digits - 1);
        int max = (int) Math.pow(10, digits) - 1;

        return String.valueOf((int) (Math.random() * (max - min + 1)) + min);
    }

    public static String randomFirstName() {
        return pickRandom(FIRST_NAMES);
    }

    public static String randomLastName() {
        return pickRandom(LAST_NAMES);
    }

    // EMP prefix + 5–7 random digits
    public static String generateEmployeeId() {
        int digits = (int) (Math.random() * 3) + 5;

        StringBuilder number = new StringBuilder();

        for (int i = 0; i < digits; i++) {
            number.append((int) (Math.random() * 10));
        }

        return "EMP" + number;
    }

    private static String pickRandom(String[] values) {
        return values[(int) (Math.random() * values.length)];
    }
}