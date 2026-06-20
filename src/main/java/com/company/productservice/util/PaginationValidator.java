package com.company.productservice.util;

import com.company.productservice.exception.ValidationException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.function.Predicate;

@Component
public class PaginationValidator {

    private static final int MAX_PAGE_SIZE = 100;

    public Mono<Void> validate(int page, int size) {
        return Mono.fromRunnable(() -> {
            if (page < 0) {
                throw new ValidationException("Page number must be greater than or equal to zero");
            }
            if (size <= 0) {
                throw new ValidationException("Page size must be greater than zero");
            }
            if (size > MAX_PAGE_SIZE) {
                throw new ValidationException("Page size must not exceed " + MAX_PAGE_SIZE);
            }
        });
    }

    public boolean isValidPage(int page) {
        return page >= 0;
    }

    public boolean isValidSize(int size) {
        Predicate<Integer> isPositive = value -> value > 0;
        Predicate<Integer> isWithinLimit = value -> value <= MAX_PAGE_SIZE;
        return isPositive.and(isWithinLimit).test(size);
    }
}
