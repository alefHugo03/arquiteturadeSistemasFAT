package com.deliverytech.delivery_api.dto.responses;

import com.deliverytech.delivery_api.enums.StatusPedidos;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter

public class PedidoResponseDTO {
    private Long id;
    private LocalDateTime dataPedido;
    private String enderecoEntrega;
    private String numeroPedido;
    private BigDecimal taxaEntrega;
    private BigDecimal valorTotal;
    private StatusPedidos status;
    private String nomeCliente;
    private String nomeRestaurante;
}
