package com.deliverytech.delivery_api.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ClienteDTO {

    @NotBlank(message = "O Nome é obrigatório")
    private String nome;

    @NotBlank(message = "O Email é obrigatório")
    @Email(message = "Email inválido")
    private String email;

    @NotBlank(message = "O Telefone é obrigatório")
    @Pattern(regexp = "\\d{10,11}")
    private String telefone;
}
//