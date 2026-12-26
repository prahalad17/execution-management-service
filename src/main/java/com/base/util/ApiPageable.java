package com.base.util;

import com.base.exception.BadRequestException;
import org.springframework.data.domain.*;

import java.util.Set;

public final class ApiPageable {
    private ApiPageable() {
    }

    public static Pageable of(int page, int size, String sort, String direction, Set<String> allowed) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > 1_000_000L)
            throw new BadRequestException("Page must be non-negative and size must be between 1 and 100");
        if (!allowed.contains(sort)) throw new BadRequestException("Unsupported sort field");
        try {
            return PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(direction), sort));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid sort direction");
        }
    }
}
