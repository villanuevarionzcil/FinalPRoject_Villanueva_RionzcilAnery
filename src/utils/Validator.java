package utils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Validator - Utility class for input validation and user feedback.
 * All methods are static for stateless, reusable validation.
 */
public class Validator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ─── String Checks ──────────────────────────────────────────────────────

    /** Returns true if the string is null or blank */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** Returns true if all provided strings are non-empty */
    public static boolean allFilled(String... values) {
        for (String v : values) {
            if (isEmpty(v)) return false;
        }
        return true;
    }

    /** Returns true if string length is within bounds (inclusive) */
    public static boolean lengthOk(String value, int min, int max) {
        if (value == null) return false;
        int len = value.trim().length();
        return len >= min && len <= max;
    }

    // ─── Numeric Checks ─────────────────────────────────────────────────────

    /** Returns true if the string represents a valid positive double */
    public static boolean isPositiveDouble(String value) {
        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Returns true if the string represents a valid positive integer */
    public static boolean isPositiveInt(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // ─── Date Checks ────────────────────────────────────────────────────────

    /** Returns true if the string matches yyyy-MM-dd format */
    public static boolean isValidDate(String value) {
        if (isEmpty(value)) return false;
        try {
            LocalDate.parse(value.trim(), DATE_FORMAT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /** Returns true if startDate is before or equal to endDate */
    public static boolean isDateRangeValid(String start, String end) {
        try {
            LocalDate s = LocalDate.parse(start.trim(), DATE_FORMAT);
            LocalDate e = LocalDate.parse(end.trim(), DATE_FORMAT);
            return !s.isAfter(e);
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    // ─── Email Check ─────────────────────────────────────────────────────────

    /** Simple email format check */
    public static boolean isValidEmail(String value) {
        if (isEmpty(value)) return false;
        return value.trim().matches("^[\\w.%-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    // ─── GUI Helpers ─────────────────────────────────────────────────────────

    /** Shows a styled error dialog */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows a styled info dialog */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Shows a confirmation dialog. Returns true if user clicks Yes. */
    public static boolean confirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, "Confirm Action",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    /** Highlights a field if validation fails (uses dark theme colors) */
    public static void highlightField(JTextField field, boolean valid) {
        field.setBackground(valid ? new Color(51, 65, 85) : new Color(127, 29, 29)); // Slate-600 or Dark Red
    }
}
