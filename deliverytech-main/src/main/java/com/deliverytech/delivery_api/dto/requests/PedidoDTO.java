package com.deliverytech.delivery_api.dto.requests;

import com.deliverytech.delivery_api.model.Cliente;
import com.deliverytech.delivery_api.model.Restaurante;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NonNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data

public class PedidoDTO {
    @NotBlank(message = "Precisa colocar o endereço de entrega")
    private String enderecoEntrega;

    @NotNull(message = "O ID do cliente não pode ser nulo")
    @Positive(message = "O valor não pode ser negativo")
    private Long clienteId;

    @NotNull(message = "O ID do restaurante não pode ser nulo")
    @Positive(message = "O valor não pode ser negativo")
    private Long restauranteId;
}
