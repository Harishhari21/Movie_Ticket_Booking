package com.ciniticket.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatCategoryDto {

    private Long id;

    @NotNull(message = "Theatre is required")
    private Long theatreId;

    private Long screenId;

    @NotBlank(message = "Category name is required (e.g. Silver, Gold, Platinum, Recliner)")
    private String categoryName;

    @NotNull(message = "Default price is required")
    @DecimalMin(value = "10.00", message = "Price must be at least ₹10.00")
    private BigDecimal defaultPrice;

    private Integer displayOrder;
    private String colorCode;
}
