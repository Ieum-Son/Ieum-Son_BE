package org.gh7035.ieumson.domain.progress.controller.dto.ranking;

import org.gh7035.ieumson.domain.progress.model.enums.GoldTransactionType;

import java.time.LocalDateTime;
import java.util.List;

public record GoldHistoryResponse(
        int balance,
        List<GoldTransactionResponse> items
) {
    public record GoldTransactionResponse(
            Long id,
            int amount,
            GoldTransactionType type,
            String description,
            LocalDateTime createdAt
    ) {
    }
}
