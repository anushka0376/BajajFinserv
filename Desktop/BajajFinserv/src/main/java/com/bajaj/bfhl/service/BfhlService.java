package com.bajaj.bfhl.service;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;

/**
 * Service interface for BFHL data processing operations.
 * Defines the contract for processing the input data array.
 */
public interface BfhlService {

    /**
     * Processes the input data array and returns a structured response
     * containing categorized numbers, alphabets, special characters,
     * their sum, and the concatenated alternating-caps string.
     *
     * @param request the incoming request containing the data array
     * @return {@link BfhlResponse} with all processed fields populated
     */
    BfhlResponse processData(BfhlRequest request);
}
