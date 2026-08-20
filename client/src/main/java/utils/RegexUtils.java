package utils;

import javafx.application.Application;
import javafx.stage.Stage;

import java.util.regex.Pattern;

/**
 * Utility class for performing regex-based validations.
 * Provides methods for generic string validation and specific email validation.
 */
public class RegexUtils  {

    /**
     * Validates a given input string against a specified regular expression pattern.
     *
     * @param input the input string to be validated; null values are considered invalid.
     * @param regex the regular expression pattern to validate the input against; null patterns are invalid.
     * @return true if the input matches the regex, false otherwise.
     */
    public static boolean validate(String input, String regex) {
        if (input == null || regex == null) {
            return false;
        }
        Pattern pattern = Pattern.compile(regex);
        return pattern.matcher(input).matches();
    }

    /**
     * Validates if a given email address conforms to the standard email format.
     * Uses a predefined regex pattern from the {@link Constants#EmailRegex}.
     *
     * @param email the email address to validate; null or empty values are considered invalid.
     * @return true if the email is valid, false otherwise.
     */
    public static boolean validateEmail(String email) {
        return validate(email, Constants.EmailRegex);
    }


}
