package com.bajaj.bfhl.controller;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;
import com.bajaj.bfhl.dto.ErrorResponse;
import com.bajaj.bfhl.service.BfhlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing the /bfhl endpoint.
 *
 * <p>POST /bfhl – processes input data array and returns categorized results.
 */
@RestController
@RequestMapping("/bfhl")
public class BfhlController {

    private final BfhlService bfhlService;

    public BfhlController(BfhlService bfhlService) {
        this.bfhlService = bfhlService;
    }

    /**
     * POST /bfhl
     *
     * <p>Accepts a JSON body with a "data" array, processes each element, and
     * returns a structured response containing even/odd numbers, alphabets,
     * special characters, their sum, and a concatenated alternating-caps string.
     *
     * @param request validated request DTO
     * @return {@code 200 OK} with {@link BfhlResponse} on success,
     *         {@code 400 Bad Request} on validation error
     */
    @PostMapping
    public ResponseEntity<?> processData(@Valid @RequestBody BfhlRequest request) {
        BfhlResponse response = bfhlService.processData(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /bfhl
     *
     * <p>Operation code endpoint – returns HTTP 405 METHOD_NOT_ALLOWED
     * to signal that only POST is supported.
     */
    @GetMapping
    public ResponseEntity<ErrorResponse> methodNotAllowed() {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ErrorResponse("GET method is not supported. Use POST /bfhl"));
    }
}
