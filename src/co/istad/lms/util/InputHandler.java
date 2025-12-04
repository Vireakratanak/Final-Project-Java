// src/main/java/co/istad/lms/util/InputHandler.java
package co.istad.lms.util;

import java.util.InputMismatchException;
import java.util.Scanner;

public class InputHandler {
    private static Scanner scanner = new Scanner(System.in);

    public static String getString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static String getNonEmptyString(String prompt, String errorMessage) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            } else {
                System.out.println(errorMessage);
            }
        }
    }

    public static int getInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine(); // Consume the invalid input
            }
        }
    }

    public static int getPositiveInt(String prompt) {
        while (true) {
            int value = getInt(prompt);
            if (value >= 0) { // Allow 0 for quantities
                return value;
            } else {
                System.out.println("Input must be a non-negative number.");
            }
        }
    }

    public static boolean getBoolean(String prompt) {
        while (true) {
            String input = getNonEmptyString(prompt + " (y/n): ", "Please enter 'y' or 'n'.").toLowerCase();
            if (input.equals("y")) {
                return true;
            } else if (input.equals("n")) {
                return false;
            } else {
                System.out.println("Invalid input. Please enter 'y' or 'n'.");
            }
        }
    }

    // Method to consume leftover newline after nextInt() etc.
    public static void consumeNewline() {
        scanner.nextLine();
    }
}