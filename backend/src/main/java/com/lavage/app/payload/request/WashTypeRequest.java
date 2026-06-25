package com.lavage.app.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WashTypeRequest {
    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    private String description;

    @NotNull(message = "Le prix est obligatoire")
    private Double price;

    @NotNull(message = "La durée estimée est obligatoire")
    private Integer estimatedDuration;

    @NotNull(message = "L'ID de la station est obligatoire")
    private Long carWashId;
}
