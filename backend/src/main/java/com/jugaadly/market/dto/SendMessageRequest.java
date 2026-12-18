package com.jugaadly.market.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(

        @NotBlank
        @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-"
                   + "[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-"
                   + "[0-9a-fA-F]{12}$",
            message = "Invalid client message UUID"
        )
        String clientMessageId,

        @NotBlank
        @Size(max = 2000)
        String messageText

) {
}
