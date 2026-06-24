package com.bajaj.bfhl.controller;

import com.bajaj.bfhl.dto.BfhlResponse;
import com.bajaj.bfhl.service.BfhlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration-style tests for {@link BfhlController} using MockMvc.
 *
 * Tests:
 *  - Successful POST /bfhl returns 200 + correct JSON fields
 *  - POST /bfhl with missing "data" field returns 400
 *  - POST /bfhl with malformed JSON returns 400
 *  - GET /bfhl returns 405 METHOD_NOT_ALLOWED
 */
@WebMvcTest(BfhlController.class)
class BfhlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BfhlService bfhlService;

    @Autowired
    private ObjectMapper objectMapper;

    // ─────────────────────────────────────────────────────────────────────────
    // Happy-path POST
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – returns 200 with all expected JSON fields")
    void postBfhl_success() throws Exception {
        BfhlResponse mockResponse = BfhlResponse.builder()
                .isSuccess(true)
                .userId("anushka_bhatnagar_16082005")
                .email("anushka0376.be23@chitkara.edu.in")
                .rollNumber("2310990376")
                .oddNumbers(List.of("1"))
                .evenNumbers(List.of("334", "4"))
                .alphabets(List.of("A", "R"))
                .specialCharacters(List.of("$"))
                .sum("339")
                .concatString("Ra")
                .build();

        when(bfhlService.processData(any())).thenReturn(mockResponse);

        String requestBody = """
                {
                  "data": ["a", "1", "334", "4", "R", "$"]
                }
                """;

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.user_id").value("anushka_bhatnagar_16082005"))
                .andExpect(jsonPath("$.email").value("anushka0376.be23@chitkara.edu.in"))
                .andExpect(jsonPath("$.roll_number").value("2310990376"))
                .andExpect(jsonPath("$.odd_numbers[0]").value("1"))
                .andExpect(jsonPath("$.even_numbers[0]").value("334"))
                .andExpect(jsonPath("$.even_numbers[1]").value("4"))
                .andExpect(jsonPath("$.alphabets[0]").value("A"))
                .andExpect(jsonPath("$.alphabets[1]").value("R"))
                .andExpect(jsonPath("$.special_characters[0]").value("$"))
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value("Ra"));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Validation error – null data field
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – returns 400 when 'data' field is null")
    void postBfhl_nullData_returns400() throws Exception {
        String requestBody = """
                {
                  "data": null
                }
                """;

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Validation error – missing data field entirely
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – returns 400 when 'data' field is missing")
    void postBfhl_missingData_returns400() throws Exception {
        String requestBody = "{}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Malformed JSON body
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – returns 400 on malformed JSON")
    void postBfhl_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /bfhl should return 405
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /bfhl – returns 405 METHOD_NOT_ALLOWED")
    void getBfhl_returns405() throws Exception {
        mockMvc.perform(get("/bfhl"))
                .andExpect(status().isMethodNotAllowed());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Empty array – should still succeed with 200
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – empty array returns 200 with is_success=true")
    void postBfhl_emptyArray_returns200() throws Exception {
        BfhlResponse mockResponse = BfhlResponse.builder()
                .isSuccess(true)
                .userId("anushka_bhatnagar_16082005")
                .email("anushka0376.be23@chitkara.edu.in")
                .rollNumber("2310990376")
                .oddNumbers(List.of())
                .evenNumbers(List.of())
                .alphabets(List.of())
                .specialCharacters(List.of())
                .sum("0")
                .concatString("")
                .build();

        when(bfhlService.processData(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": []}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.concat_string").value(""));
    }
}
