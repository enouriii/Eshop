package com.eshop.backend.dto;

import org.springframework.data.domain.Page;
import java.util.List;

public record PageDto<T>(
        List<T> contenu,
        int page,
        int taille,
        long totalElements,
        int totalPages,
        boolean premiere,
        boolean derniere
) {
    public static <T> PageDto<T> de(Page<T> p) {
        return new PageDto<>(p.getContent(), p.getNumber(), p.getSize(),
                p.getTotalElements(), p.getTotalPages(), p.isFirst(), p.isLast());
    }
}