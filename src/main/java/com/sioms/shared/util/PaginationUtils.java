
package com.sioms.shared.util;

import com.sioms.shared.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PaginationUtils {

    private PaginationUtils() {
    }

    public static Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Set<String> allowedSortFields) {

        // Validate page number
        if (page < 0) {
            throw new InvalidRequestException(
                    "Page number must not be negative"
            );
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new InvalidRequestException(
                    "Page size must be between 1 and 100"
            );
        }

        // Validate sorting field
        if (!allowedSortFields.contains(sortBy)) {
            throw new InvalidRequestException(
                    "Invalid sorting field: " + sortBy
            );
        }

        // Validate sorting direction
        if (!sortDir.equalsIgnoreCase("asc")
                && !sortDir.equalsIgnoreCase("desc")) {

            throw new InvalidRequestException(
                    "Sorting direction must be asc or desc"
            );
        }

        // Create sorting
        Sort sort = Sort.by(
                Sort.Direction.fromString(sortDir),
                sortBy
        );

        // Add ID as secondary sorting
        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id").ascending());
        }

        // Return pageable object
        return PageRequest.of(page, size, sort);
    }
}
