package com.deliverytech.delivery_api.service;

import com.deliverytech.delivery_api.dto.requests.TotalVendasPorRestauranteDTO;
import com.deliverytech.delivery_api.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RelatorioService {
    private final PedidoRepository  pedidoRepository;

    public List<TotalVendasPorRestauranteDTO> totalVendasPorRestaurante() {
        return pedidoRepository.totalVendasPorRestaurante();
    }


    public List<Object[]> rankingClientes(){
        return pedidoRepository.rankingClientes();
    }
}
