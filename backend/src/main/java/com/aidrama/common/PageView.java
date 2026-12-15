package com.aidrama.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageView<T>(List<T> content, long total, int page, int size, int totalPages) {

    public static <T> PageView<T> of(Page<T> page) {
        return new PageView<>(page.getContent(), page.getTotalElements(), page.getNumber(), page.getSize(), page.getTotalPages());
    }

    public static <E, T> PageView<T> of(Page<E> page, List<T> content) {
        return new PageView<>(content, page.getTotalElements(), page.getNumber(), page.getSize(), page.getTotalPages());
    }
}
