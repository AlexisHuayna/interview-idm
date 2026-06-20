package com.company.productservice.util;

import com.company.productservice.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class PaginationValidatorTest {

    private final PaginationValidator paginationValidator = new PaginationValidator();

    @Test
    @DisplayName("Should validate correct pagination parameters")
    void shouldValidateCorrectPaginationParameters() {
        StepVerifier.create(paginationValidator.validate(0, 10))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should reject negative page number")
    void shouldRejectNegativePageNumber() {
        StepVerifier.create(paginationValidator.validate(-1, 10))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    @DisplayName("Should reject invalid page size")
    void shouldRejectInvalidPageSize() {
        StepVerifier.create(paginationValidator.validate(0, 0))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    @DisplayName("Should reject page size above maximum")
    void shouldRejectPageSizeAboveMaximum() {
        StepVerifier.create(paginationValidator.validate(0, 101))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    @DisplayName("Should evaluate predicate helpers")
    void shouldEvaluatePredicateHelpers() {
        assertThat(paginationValidator.isValidPage(0)).isTrue();
        assertThat(paginationValidator.isValidPage(-1)).isFalse();
        assertThat(paginationValidator.isValidSize(10)).isTrue();
        assertThat(paginationValidator.isValidSize(0)).isFalse();
    }
}
