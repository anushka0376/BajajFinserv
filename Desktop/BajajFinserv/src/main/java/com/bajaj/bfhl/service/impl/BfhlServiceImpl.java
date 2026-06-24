package com.bajaj.bfhl.service.impl;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;
import com.bajaj.bfhl.service.BfhlService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link BfhlService}.
 *
 * <p>Processes input data arrays and extracts:
 * <ul>
 *   <li>Even numbers</li>
 *   <li>Odd numbers</li>
 *   <li>Alphabets (converted to uppercase)</li>
 *   <li>Special characters</li>
 *   <li>Sum of all numeric values</li>
 *   <li>Concatenated alphabets in reverse order with alternating caps</li>
 * </ul>
 */
@Service
public class BfhlServiceImpl implements BfhlService {

    @Value("${app.user.full-name}")
    private String fullName;

    @Value("${app.user.dob}")
    private String dob;

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll-number}")
    private String rollNumber;

    /**
     * Builds the user_id in the format: {full_name_ddmmyyyy} (all lowercase).
     * E.g. "john_doe_17091999"
     */
    private String buildUserId() {
        // fullName already has underscores between name parts (e.g. "john_doe")
        return (fullName + "_" + dob).toLowerCase();
    }

    @Override
    public BfhlResponse processData(BfhlRequest request) {
        List<String> data = request.getData();

        List<String> evenNumbers      = new ArrayList<>();
        List<String> oddNumbers       = new ArrayList<>();
        List<String> alphabets        = new ArrayList<>();
        List<String> specialChars     = new ArrayList<>();
        long         sum              = 0;

        for (String item : data) {
            String trimmed = item.trim();

            if (isNumber(trimmed)) {
                long value = Long.parseLong(trimmed);
                sum += value;
                if (value % 2 == 0) {
                    evenNumbers.add(trimmed);
                } else {
                    oddNumbers.add(trimmed);
                }
            } else if (isAlphaOnly(trimmed)) {
                // Convert every alphabet token to uppercase
                alphabets.add(trimmed.toUpperCase());
            } else {
                // Anything that is neither a pure number nor pure alphabetic is special
                specialChars.add(trimmed);
            }
        }

        String concatString = buildConcatString(alphabets);

        return BfhlResponse.builder()
                .isSuccess(true)
                .userId(buildUserId())
                .email(email)
                .rollNumber(rollNumber)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialChars)
                .sum(String.valueOf(sum))
                .concatString(concatString)
                .build();
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Returns true if the string represents a valid integer (positive or negative).
     */
    public boolean isNumber(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            Long.parseLong(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Returns true if every character in the string is an ASCII letter.
     */
    public boolean isAlphaOnly(String s) {
        if (s == null || s.isEmpty()) return false;
        for (char c : s.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Builds the concat_string:
     * <ol>
     *   <li>Gather all individual alphabet characters from the (already-uppercased) tokens,
     *       preserving their original relative order.</li>
     *   <li>Reverse the full character list.</li>
     *   <li>Apply alternating caps: even index → uppercase, odd index → lowercase.</li>
     * </ol>
     *
     * <p>Example A: alphabets = ["A","R"] → chars = ['A','R'] → reversed = ['R','A']
     *              → alternating = "Ra"
     *
     * <p>Example C: alphabets = ["A","ABCD","DOE"]
     *              → chars = ['A','A','B','C','D','D','O','E']
     *              → reversed = ['E','O','D','D','C','B','A','A']
     *              → alternating = "EoDdCbAa"
     */
    public String buildConcatString(List<String> alphabets) {
        // 1. Flatten all chars (already uppercase)
        StringBuilder sb = new StringBuilder();
        for (String token : alphabets) {
            sb.append(token);
        }

        // 2. Reverse
        String reversed = sb.reverse().toString();

        // 3. Alternating caps: index 0 → upper, index 1 → lower, etc.
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < reversed.length(); i++) {
            char c = reversed.charAt(i);
            if (i % 2 == 0) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }
}
