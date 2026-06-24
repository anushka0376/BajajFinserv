package com.bajaj.bfhl.service;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;
import com.bajaj.bfhl.service.impl.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link BfhlServiceImpl}.
 *
 * Covers:
 *  - Example A from the problem statement
 *  - Example B from the problem statement
 *  - Example C from the problem statement
 *  - Empty data array
 *  - Only numbers
 *  - Only alphabets
 *  - Only special characters
 *  - Mixed negative numbers
 *  - isNumber() and isAlphaOnly() helper methods
 *  - buildConcatString() helper method
 */
@ExtendWith(MockitoExtension.class)
class BfhlServiceImplTest {

    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BfhlServiceImpl();
        // Inject @Value fields via ReflectionTestUtils
        ReflectionTestUtils.setField(service, "fullName",   "anushka_bhatnagar");
        ReflectionTestUtils.setField(service, "dob",        "16082005");
        ReflectionTestUtils.setField(service, "email",      "anushka0376.be23@chitkara.edu.in");
        ReflectionTestUtils.setField(service, "rollNumber", "2310990376");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Example A: ["a", "1", "334", "4", "R", "$"]
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Example A – mixed input with numbers, alphabets and special chars")
    void testExampleA() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("a", "1", "334", "4", "R", "$"));
        BfhlResponse response = service.processData(request);

        assertTrue(response.isSuccess());
        assertEquals("anushka_bhatnagar_16082005", response.getUserId());
        assertEquals("anushka0376.be23@chitkara.edu.in", response.getEmail());
        assertEquals("2310990376",                    response.getRollNumber());

        assertEquals(List.of("1"),         response.getOddNumbers());
        assertEquals(List.of("334", "4"),  response.getEvenNumbers());
        assertEquals(List.of("A", "R"),    response.getAlphabets());
        assertEquals(List.of("$"),         response.getSpecialCharacters());
        assertEquals("339",               response.getSum());
        assertEquals("Ra",                response.getConcatString());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Example B: ["2", "a", "y", "4", "&", "-", "*", "5", "92", "b"]
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Example B – larger mixed input")
    void testExampleB() {
        BfhlRequest request = new BfhlRequest(
                Arrays.asList("2", "a", "y", "4", "&", "-", "*", "5", "92", "b"));
        BfhlResponse response = service.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(List.of("5"),              response.getOddNumbers());
        assertEquals(List.of("2", "4", "92"),   response.getEvenNumbers());
        assertEquals(List.of("A", "Y", "B"),    response.getAlphabets());
        assertEquals(List.of("&", "-", "*"),    response.getSpecialCharacters());
        assertEquals("103",                     response.getSum());
        assertEquals("ByA",                     response.getConcatString());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Example C: ["A", "ABCD", "DOE"]
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Example C – only multi-char alphabetic tokens")
    void testExampleC() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("A", "ABCD", "DOE"));
        BfhlResponse response = service.processData(request);

        assertTrue(response.isSuccess());
        assertTrue(response.getOddNumbers().isEmpty());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertEquals(List.of("A", "ABCD", "DOE"), response.getAlphabets());
        assertTrue(response.getSpecialCharacters().isEmpty());
        assertEquals("0",        response.getSum());
        assertEquals("EoDdCbAa", response.getConcatString());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Edge cases
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Empty data array – all lists empty, sum 0, concatString empty")
    void testEmptyData() {
        BfhlRequest request = new BfhlRequest(Collections.emptyList());
        BfhlResponse response = service.processData(request);

        assertTrue(response.isSuccess());
        assertTrue(response.getOddNumbers().isEmpty());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertTrue(response.getAlphabets().isEmpty());
        assertTrue(response.getSpecialCharacters().isEmpty());
        assertEquals("0", response.getSum());
        assertEquals("",  response.getConcatString());
    }

    @Test
    @DisplayName("Only even numbers")
    void testOnlyEvenNumbers() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("2", "4", "100"));
        BfhlResponse response = service.processData(request);

        assertEquals(List.of("2", "4", "100"), response.getEvenNumbers());
        assertTrue(response.getOddNumbers().isEmpty());
        assertTrue(response.getAlphabets().isEmpty());
        assertEquals("106", response.getSum());
    }

    @Test
    @DisplayName("Only odd numbers")
    void testOnlyOddNumbers() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("1", "3", "7"));
        BfhlResponse response = service.processData(request);

        assertEquals(List.of("1", "3", "7"), response.getOddNumbers());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertEquals("11", response.getSum());
    }

    @Test
    @DisplayName("Only alphabets – no numbers, concatString is reversed alternating caps")
    void testOnlyAlphabets() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("z", "x"));
        BfhlResponse response = service.processData(request);

        assertEquals(List.of("Z", "X"), response.getAlphabets());
        assertEquals("0",  response.getSum());
        // reversed chars: X, Z  → "Xz"
        assertEquals("Xz", response.getConcatString());
    }

    @Test
    @DisplayName("Only special characters")
    void testOnlySpecialChars() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("@", "#", "!"));
        BfhlResponse response = service.processData(request);

        assertEquals(List.of("@", "#", "!"), response.getSpecialCharacters());
        assertEquals("0", response.getSum());
        assertEquals("",  response.getConcatString());
    }

    @Test
    @DisplayName("Zero is treated as an even number")
    void testZeroIsEven() {
        BfhlRequest request = new BfhlRequest(List.of("0"));
        BfhlResponse response = service.processData(request);

        assertEquals(List.of("0"), response.getEvenNumbers());
        assertTrue(response.getOddNumbers().isEmpty());
        assertEquals("0", response.getSum());
    }

    @Test
    @DisplayName("Negative numbers – sum should still be correct")
    void testNegativeNumbers() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("-3", "5"));
        BfhlResponse response = service.processData(request);

        // -3 is odd, 5 is odd
        assertEquals(List.of("-3", "5"), response.getOddNumbers());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertEquals("2", response.getSum());
    }

    @Test
    @DisplayName("Lowercase input alphabets are uppercased in response")
    void testLowercaseAlphabetsUppercased() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("a", "b", "c"));
        BfhlResponse response = service.processData(request);

        assertEquals(List.of("A", "B", "C"), response.getAlphabets());
    }

    @Test
    @DisplayName("user_id format is correct: fullname_dob")
    void testUserIdFormat() {
        BfhlRequest request = new BfhlRequest(List.of("1"));
        BfhlResponse response = service.processData(request);

        assertEquals("anushka_bhatnagar_16082005", response.getUserId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Unit tests for private/package-private helper methods
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("isNumber() – valid integers")
    void testIsNumber_Valid() {
        assertTrue(service.isNumber("0"));
        assertTrue(service.isNumber("123"));
        assertTrue(service.isNumber("-7"));
        assertTrue(service.isNumber("999999999"));
    }

    @Test
    @DisplayName("isNumber() – invalid inputs")
    void testIsNumber_Invalid() {
        assertFalse(service.isNumber(null));
        assertFalse(service.isNumber(""));
        assertFalse(service.isNumber("abc"));
        assertFalse(service.isNumber("1.5"));
        assertFalse(service.isNumber("12a"));
        assertFalse(service.isNumber("$"));
    }

    @Test
    @DisplayName("isAlphaOnly() – purely alphabetic strings")
    void testIsAlphaOnly_Valid() {
        assertTrue(service.isAlphaOnly("a"));
        assertTrue(service.isAlphaOnly("ABC"));
        assertTrue(service.isAlphaOnly("Hello"));
    }

    @Test
    @DisplayName("isAlphaOnly() – non-purely-alphabetic strings")
    void testIsAlphaOnly_Invalid() {
        assertFalse(service.isAlphaOnly(null));
        assertFalse(service.isAlphaOnly(""));
        assertFalse(service.isAlphaOnly("1"));
        assertFalse(service.isAlphaOnly("a1"));
        assertFalse(service.isAlphaOnly("@"));
        assertFalse(service.isAlphaOnly("hello world"));
    }

    @Test
    @DisplayName("buildConcatString() – empty list returns empty string")
    void testBuildConcatString_Empty() {
        assertEquals("", service.buildConcatString(Collections.emptyList()));
    }

    @Test
    @DisplayName("buildConcatString() – single char token")
    void testBuildConcatString_SingleChar() {
        // alphabets = ["A"] → reversed = "A" → alternating = "A"
        assertEquals("A", service.buildConcatString(List.of("A")));
    }

    @Test
    @DisplayName("buildConcatString() – Example A: [A, R] → 'Ra'")
    void testBuildConcatString_ExampleA() {
        assertEquals("Ra", service.buildConcatString(Arrays.asList("A", "R")));
    }

    @Test
    @DisplayName("buildConcatString() – Example C: [A, ABCD, DOE] → 'EoDdCbAa'")
    void testBuildConcatString_ExampleC() {
        assertEquals("EoDdCbAa",
                service.buildConcatString(Arrays.asList("A", "ABCD", "DOE")));
    }
}
