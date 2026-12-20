package util;

import javax.swing.*;
import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Friendly input validation for the forms. Every check shows a clear
 * message dialog and returns a sentinel (null / false) instead of letting
 * bad input reach the database as a raw SQL error.
 */
public class Validation {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE =
            Pattern.compile("^[+()\\-\\s0-9]{7,15}$");

    private Validation() {}

    private static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message,
                "Please check your input", JOptionPane.WARNING_MESSAGE);
    }

    /** Required text field. Returns trimmed text, or null if empty. */
    public static String required(Component parent, JTextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) {
            warn(parent, label + " is required.");
            field.requestFocusInWindow();
            return null;
        }
        return value;
    }

    /** Optional email: empty is allowed, non-empty must look like an email. */
    public static boolean validEmail(Component parent, JTextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) return true;
        if (!EMAIL.matcher(value).matches()) {
            warn(parent, label + " doesn't look like a valid email address.\n"
                    + "Example: name@example.com");
            field.requestFocusInWindow();
            return false;
        }
        return true;
    }

    /** Optional phone: empty allowed, else 7-15 digits/spaces/+()- characters. */
    public static boolean validPhone(Component parent, JTextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) return true;
        long digits = value.chars().filter(Character::isDigit).count();
        if (!PHONE.matcher(value).matches() || digits < 7) {
            warn(parent, label + " doesn't look like a valid phone number.");
            field.requestFocusInWindow();
            return false;
        }
        return true;
    }

    /**
     * Non-negative amount. Returns the value, or null (after a friendly
     * message) if the field is empty, not a number, or negative.
     */
    public static Double amount(Component parent, JTextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim()
                .replace(",", "").replace("₹", "").trim();
        if (value.isEmpty()) {
            warn(parent, label + " is required.");
            field.requestFocusInWindow();
            return null;
        }
        try {
            double amount = Double.parseDouble(value);
            if (amount < 0) {
                warn(parent, label + " cannot be negative.");
                field.requestFocusInWindow();
                return null;
            }
            return amount;
        } catch (NumberFormatException e) {
            warn(parent, label + " must be a number, e.g. 5000 or 4999.50.");
            field.requestFocusInWindow();
            return null;
        }
    }

    /**
     * Optional date in yyyy-mm-dd. Returns the date, or null if the field is
     * empty. On a malformed date shows a message and returns null too —
     * use {@link #dateValid} first when empty-vs-invalid matters.
     */
    public static LocalDate date(Component parent, JTextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) return null;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            warn(parent, label + " must be a real date in yyyy-mm-dd format,\n"
                    + "e.g. 2027-01-15.");
            field.requestFocusInWindow();
            return null;
        }
    }

    /** True if the field is empty or a valid yyyy-mm-dd date. */
    public static boolean dateValid(Component parent, JTextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) return true;
        try {
            LocalDate.parse(value);
            return true;
        } catch (DateTimeParseException e) {
            warn(parent, label + " must be a real date in yyyy-mm-dd format,\n"
                    + "e.g. 2027-01-15.");
            field.requestFocusInWindow();
            return false;
        }
    }

    /** Deadline must not be before start date (when both are given). */
    public static boolean dateOrder(Component parent, LocalDate start,
                                    LocalDate end, String startLabel, String endLabel) {
        if (start != null && end != null && end.isBefore(start)) {
            warn(parent, endLabel + " cannot be before " + startLabel + ".");
            return false;
        }
        return true;
    }
}
