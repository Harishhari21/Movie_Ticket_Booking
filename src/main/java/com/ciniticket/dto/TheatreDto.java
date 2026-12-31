package com.ciniticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheatreDto {

    private Long id;

    @NotBlank(message = "Theatre name is required")
    private String theatreName;

    @NotNull(message = "City is required")
    private Long cityId;

    @NotBlank(message = "Address is required")
    private String addressLine;

    @NotBlank(message = "State is required")
    private String stateName;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits")
    private String pincode;

    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Contact phone must be exactly 10 digits")
    private String contactPhone;
}
