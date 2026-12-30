package com.ciniticket.dto;

import com.ciniticket.enums.ScreenType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScreenDto {

    private Long id;

    @NotNull(message = "Theatre is required")
    private Long theatreId;

    @NotBlank(message = "Screen name is required")
    private String screenName;

    @NotNull(message = "Number of rows is required")
    @Min(value = 1, message = "Screen must have at least 1 row")
    @Max(value = 50, message = "Screen can have at most 50 rows (A-Z, AA-AX)")
    private Integer totalRows;

    @NotNull(message = "Number of columns is required")
    @Min(value = 1, message = "Screen must have at least 1 column")
    @Max(value = 40, message = "Screen can have at most 40 columns")
    private Integer totalColumns;

    @NotNull(message = "Screen type is required")
    private ScreenType screenType;

    // Row category mapping (e.g. "A" -> categoryId, "B" -> categoryId)
    private Map<String, Long> rowCategoryMapping;
}
