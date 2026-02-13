package com.deliverytech.delivery_api.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deliverytech.delivery_api.dto.requests.ItemPedidoDTO;
import com.deliverytech.delivery_api.dto.requests.PedidoDTO;
import com.deliverytech.delivery_api.dto.responses.PedidoResponseDTO;
import com.deliverytech.delivery_api.enums.StatusPedidos;
import com.deliverytech.delivery_api.exceptions.BusinessException;
import com.deliverytech.delivery_api.exceptions.EntityNotFoundException;
import com.deliverytech.delivery_api.model.Cliente;
import com.deliverytech.delivery_api.model.ItemPedido;
import com.deliverytech.delivery_api.model.Pedido;
import com.deliverytech.delivery_api.model.Produto;
import com.deliverytech.delivery_api.model.Restaurante;
import com.deliverytech.delivery_api.repository.ClienteRepository;
import com.deliverytech.delivery_api.repository.ItemPedidoRepository;
import com.deliverytech.delivery_api.repository.PedidoRepository;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.repository.RestauranteRepository;


/**
 * Serviço responsável pelo gerenciamento de Pedidos.
 */
@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final RestauranteRepository restauranteRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ProdutoRepository produtoRepository;

    private final ModelMapper mapper;

    private PedidoResponseDTO toResponseDTO(Pedido pedido){
        return mapper.map(pedido, PedidoResponseDTO.class);
    }

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
            RestauranteRepository restauranteRepository, ItemPedidoRepository itemPedidoRepository, ModelMapper mapper, ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.restauranteRepository = restauranteRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.produtoRepository = produtoRepository;
        this.mapper = mapper;
    }

    /**
     * Cria um novo pedido para um cliente em um restaurante específico.
     *
     * @param dto Dados do pedido (cliente, restaurante, itens).
     * @return DTO do pedido criado com status PENDENTE.
     */
    @Transactional
    public PedidoResponseDTO criarPedido(PedidoDTO dto){
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
            .orElseThrow(()-> new EntityNotFoundException("Cliente não encontrado."));

        if(!cliente.isAtivo()){
            throw new BusinessException("Cliente inativo não pode fazer pedidos.");
        }

        Restaurante restaurante = restauranteRepository.findById(dto.getRestauranteId())
            .orElseThrow(()-> new EntityNotFoundException("Restaurante não encontrado."));

            if(!restaurante.isAtivo()){
                throw new BusinessException("Restaurante inativo não pode receber pedidos.");
            }

        Pedido entradaPedido = new Pedido();
        entradaPedido.setCliente(cliente);
        entradaPedido.setRestaurante(restaurante);
        entradaPedido.setStatus(StatusPedidos.PENDENTE);
        entradaPedido.setEnderecoEntrega(dto.getEnderecoEntrega());
        entradaPedido.setItens(new ArrayList<>());

        BigDecimal total = BigDecimal.ZERO;

        for(ItemPedidoDTO itemDTO : dto.getItens()){
            Produto produto = produtoRepository.findById(itemDTO.getProdutoId())
                .orElseThrow(()-> new EntityNotFoundException("Produto não encontrado."));

            if(!produto.getRestaurante().getId().equals(restaurante.getId())){
                throw new BusinessException("Produto " + produto.getNome() + " não pertence ao restaurante do pedido.");
            }

            if(!produto.isDisponivel()){
                throw new BusinessException("Produto " + produto.getNome() + " não está disponível para venda.");
            }

            ItemPedido item = new ItemPedido();

            item.setPedido(entradaPedido);
            item.setProduto(produto);

            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(produto.getPreco());

            BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));
            item.setSubtotal(subtotal);

            entradaPedido.getItens().add(item);

            total = total.add(subtotal);
        }

        entradaPedido.setValorTotal(total);

        Pedido salvo = pedidoRepository.save(entradaPedido);

        return toResponseDTO(salvo);
    }

    /**
     * Confirma um pedido que estava pendente.
     *
     * @param pedidoId ID do pedido.
     * @return DTO do pedido atualizado.
     */
    @Transactional
    public PedidoResponseDTO confirmarPedido(Long pedidoId){
        Pedido pedido = pedidoRepository.findById(pedidoId)
        .orElseThrow(() -> new EntityNotFoundException("Pedido não localizado.") );

        if(pedido.getStatus() != StatusPedidos.PENDENTE){
            throw new BusinessException("Apenas pedidos PENDENTES podem ser confirmados.");
        }

        pedido.setStatus(StatusPedidos.CONFIRMADO);
        return toResponseDTO(pedido);
    }

    /**
     * Avança o status do pedido (CONFIRMADO -> PREPARANDO -> SAIU_PARA_ENTREGA -> ENTREGUE).
     *
     * @param pedidoId ID do pedido.
     * @return DTO do pedido com novo status.
     */
    @Transactional
    public PedidoResponseDTO atualizarStatus(Long pedidoId){
        Pedido pedido = pedidoRepository.findById(pedidoId)
        .orElseThrow(()-> new EntityNotFoundException("Pedido não encontrado."));

        StatusPedidos statusAtual = pedido.getStatus();

        switch(statusAtual){
            case CONFIRMADO -> pedido.setStatus(StatusPedidos.PREPARANDO);
            case PREPARANDO -> pedido.setStatus(StatusPedidos.SAIU_PARA_ENTREGA);
            case SAIU_PARA_ENTREGA -> pedido.setStatus(StatusPedidos.ENTREGUE);

            case CANCELADO, ENTREGUE -> 
                throw new BusinessException("Status do Pedido não pode mais ser avançado.");
            default ->
                throw new BusinessException("Status é inválido para avanço.");
        }
        return toResponseDTO(pedido);
    }

    /**
     * Lista itens de pedidos realizados por um cliente.
     *
     * @param clienteId ID do cliente.
     * @return Lista de pedidos.
     */
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarItensPorCliente(Long clienteId){
        return pedidoRepository.buscarItensPorClientes(clienteId)
        .stream()
        .map(this::toResponseDTO)
        .toList();
    }

    /**
     * Cancela um pedido, desde que ele não tenha sido entregue.
     *
     * @param pedidoId ID do pedido.
     * @return DTO do pedido cancelado.
     */
    @Transactional
    public PedidoResponseDTO cancelarPedido(Long pedidoId){
        Pedido pedido = pedidoRepository.findById(pedidoId)
        .orElseThrow(()-> new EntityNotFoundException("Pedido não encontrado."));

        if(pedido.getStatus() == StatusPedidos.ENTREGUE){
            throw new BusinessException("Pedido entregue não pode ser cancelado.");
        }

        pedido.setStatus(StatusPedidos.CANCELADO);
        Pedido salvo = pedidoRepository.save(pedido);
        return toResponseDTO(salvo);
    }

}
