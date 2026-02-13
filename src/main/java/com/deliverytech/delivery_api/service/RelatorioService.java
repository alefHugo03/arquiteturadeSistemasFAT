package com.deliverytech.delivery_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.deliverytech.delivery_api.dto.TotalVendasPorRestauranteDTO;
import com.deliverytech.delivery_api.repository.PedidoRepository;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pela geração de relatórios gerenciais e estatísticas de vendas.
 */
@Service
@RequiredArgsConstructor
public class RelatorioService {
    private final PedidoRepository repository;
    
    /**
     * Calcula o valor total vendido por cada restaurante.
     * 
     * @return Lista com o nome do restaurante e o valor total de vendas.
     */
    public List<TotalVendasPorRestauranteDTO> totalVendasPorRestaurante(){
        return repository.totalVendasPorRestaurante();
    }  

    /**
     * Gera um ranking dos clientes que mais fizeram pedidos.
     * 
     * @return Lista de objetos contendo dados do cliente e quantidade de pedidos.
     */
    public List<Object[]> rankingClientes(){
        return repository.rankingClientes();
    }

}
