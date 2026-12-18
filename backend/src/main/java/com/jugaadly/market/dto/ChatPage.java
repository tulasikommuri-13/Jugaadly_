package com.jugaadly.market.dto;

import java.util.List;

public record ChatPage(

        List<ChatMessageResponse> rows,

        boolean hasMore

) {
}
