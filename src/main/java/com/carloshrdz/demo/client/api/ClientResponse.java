package com.carloshrdz.demo.client.api;

public record ClientResponse(
        Long id,
        String firstName,
        String lastName,
        String email
) {
}
