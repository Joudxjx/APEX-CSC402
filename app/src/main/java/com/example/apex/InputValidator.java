
package com.example.apex;

import android.util.Patterns;

public final class InputValidator {

    private InputValidator() {
    }


    // Check empty input
    public static boolean isEmpty(String value) {

        return value == null ||
                value.trim().isEmpty();
    }


    // Validate email format
    public static boolean isValidEmail(String email) {

        if (isEmpty(email)) {
            return false;
        }

        String value = email.trim();

        return Patterns.EMAIL_ADDRESS
                .matcher(value)
                .matches()
                && value.substring(
                value.indexOf("@") + 1
        ).contains(".");
    }


    // Validate password length
    public static boolean isValidPassword(String password) {

        return password != null
                && !password.trim().isEmpty()
                && password.length() >= 6;
    }


    // Validate password confirmation
    public static boolean passwordsMatch(
            String password,
            String confirmPassword) {

        return password != null
                && password.equals(confirmPassword);
    }


    // Validate full name
    public static boolean isValidName(String name) {

        return !isEmpty(name)
                && name.trim().length() >= 2;
    }


    // Validate phone number
    public static boolean isValidPhone(String phone) {

        return !isEmpty(phone)
                && phone.trim().matches("\\+?[0-9]{8,15}");
    }


    // Validate login inputs
    public static String validateLogin(
            String email,
            String password) {

        if (isEmpty(email) || isEmpty(password)) {

            return "Please enter email and password";
        }

        if (!isValidEmail(email)) {

            return "Please enter a valid email address";
        }

        if (!isValidPassword(password)) {

            return "Password must be at least 6 characters";
        }

        return null;
    }


    // Validate registration inputs
    public static String validateRegistration(
            String name,
            String email,
            String phone,
            String password,
            String confirmPassword) {

        if (isEmpty(name)
                || isEmpty(email)
                || isEmpty(phone)
                || isEmpty(password)
                || isEmpty(confirmPassword)) {

            return "Please fill in all fields";
        }

        if (!isValidName(name)) {

            return "Please enter a valid full name";
        }

        if (!isValidEmail(email)) {

            return "Please enter a valid email address";
        }

        if (!isValidPhone(phone)) {

            return "Please enter a valid phone number";
        }

        if (!isValidPassword(password)) {

            return "Password must be at least 6 characters";
        }

        if (!passwordsMatch(password, confirmPassword)) {

            return "Passwords do not match";
        }

        return null;
    }
}
