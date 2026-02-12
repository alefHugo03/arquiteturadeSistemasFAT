package com.deliverytech.delivery_api.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data

public class RestauranteDTO {

    @NotBlank
    private String nome;

    @NotBlank
    private String categoria;

    @Size(max = 255)
    @NotBlank
    private String endereco;

    @Pattern(regexp = "\\d{10,11}")
    private String telefone;

    private BigDecimal taxaEntrega;

}
