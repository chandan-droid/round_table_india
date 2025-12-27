package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for price calculation breakdown
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceCalculationDTO {
    private Long eventId;
    private String eventName;
    private BigDecimal memberPrice;
    private String memberType;
    private List<GuestPriceDTO> guestPrices;
    private BigDecimal totalPrice;
    private String currency = "INR";

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GuestPriceDTO {
        private Long guestId;
        private String guestName;
        private BigDecimal price;
        private String category;
    }
}

