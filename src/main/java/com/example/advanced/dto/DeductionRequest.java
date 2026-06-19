package com.example.advanced.dto;

import com.example.advanced.entity.DeductionCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class DeductionRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotNull
    @DecimalMin(value = "0.0", message = "Percentage must be at least 0")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal percentage;

    @NotNull
    private DeductionCategory category;

    private boolean active = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public DeductionCategory getCategory() {
        return category;
    }

    public void setCategory(DeductionCategory category) {
        this.category = category;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
