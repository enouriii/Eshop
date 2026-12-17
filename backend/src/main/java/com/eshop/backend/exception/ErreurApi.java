package com.eshop.backend.exception;

import java.util.Map;

public record ErreurApi(
        String horodatage,
        int status,
        String erreur,
        String message,
        String chemin,
        Map<String, String> details
) {}