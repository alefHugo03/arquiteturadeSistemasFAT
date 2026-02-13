package com.deliverytech.delivery_api.service;

import java.util.List;

import com.deliverytech.delivery_api.dto.responses.ItemPedidoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.deliverytech.delivery_api.repository.ItemPedidoRepository;

/**
 * Serviço responsável por consultar os itens que compõem os pedidos.
 */
@Service
public class ItemPedidoService {

    private final ItemPedidoRepository repository;
    private final ModelMapper mapper;

    public ItemPedidoService(ItemPedidoRepository repository, ModelMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Lista todos os itens associados a um determinado pedido.
     * 
     * @param pedidoId ID do pedido.
     * @return Lista de itens do pedido.
     */
    public List<ItemPedidoResponseDTO> listarPorPedido(Long pedidoId){
        return repository.findByPedidoId(pedidoId)
            .stream()
            .map(item -> mapper.map(item, ItemPedidoResponseDTO.class))
            .toList();
    }

    
}
