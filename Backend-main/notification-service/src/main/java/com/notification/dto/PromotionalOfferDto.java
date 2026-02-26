package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromotionalOfferDto {
    private String offerCode;
    private String offerTitle;
    private String offerDescription;
    private Double discountPercentage;
    private String validUntil;
    private String targetUserEmail;
    private String targetUserPhone;
}
