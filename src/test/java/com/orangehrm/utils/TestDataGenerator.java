package com.orangehrm.utils;

import net.datafaker.Faker;

import java.util.Locale;

public class TestDataGenerator {

    private static final Faker faker = new Faker(Locale.ENGLISH);

    /**
     * Generate a realistic random first name (alphabetic only to comply with input fields)
     */
    public static String getFirstName() {
        return faker.name().firstName().replaceAll("[^a-zA-Z]", "");
    }

    /**
     * Generate a realistic random last name
     */
    public static String getLastName() {
        return faker.name().lastName().replaceAll("[^a-zA-Z]", "");
    }

    /**
     * Generate a unique 6-digit numeric employee ID
     */
    public static String getEmployeeId() {
        return String.valueOf(faker.number().numberBetween(100000, 999999));
    }

    /**
     * Generate dynamic post content for the Buzz module
     */
    public static String getBuzzPostMessage() {
        return faker.chuckNorris().fact() + " [Automated test #" + faker.number().randomNumber(4, true) + "]";
    }

    /**
     * Generate a compliant random username (at least 5 alphanumeric chars)
     */
    public static String getRandomUsername() {
        String base = faker.name().firstName().replaceAll("[^a-zA-Z]", "").toLowerCase();
        return "qa" + (base.isEmpty() ? "user" : base) + faker.number().numberBetween(100, 999);
    }

    /**
     * Generate a password satisfying OrangeHRM complexity rules (upper, lower, digit, symbol)
     */
    public static String getRandomPassword() {
        return "Test@" + faker.number().numberBetween(1000, 9999) + "aZ";
    }

    /**
     * Generate a unique email address for candidate records
     */
    public static String getRandomEmail() {
        return "qa." + faker.number().numberBetween(10000, 99999) + "@example.com";
    }
}
