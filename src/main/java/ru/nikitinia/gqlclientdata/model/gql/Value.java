package ru.nikitinia.gqlclientdata.model.gql;

import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record Value(
        Boolean onAuction,
        String productName,
        OffsetDateTime auctionEndDate,
        String brand,
        String model,
        String vehicleType
) {
}