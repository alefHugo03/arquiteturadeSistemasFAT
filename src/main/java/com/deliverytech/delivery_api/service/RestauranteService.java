package com.deliverytech.delivery_api.service;

import java.math.BigDecimal;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.deliverytech.delivery_api.dto.requests.RestauranteDTO;
import com.deliverytech.delivery_api.dto.responses.RestauranteResponseDTO;
import com.deliverytech.delivery_api.exceptions.BusinessException;
import com.deliverytech.delivery_api.exceptions.EntityNotFoundException;
import com.deliverytech.delivery_api.model.Restaurante;
import com.deliverytech.delivery_api.repository.RestauranteRepository;

import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável pelo gerenciamento de Restaurantes.
 */
@Service
public class RestauranteService {
    private final RestauranteRepository repository;
    private final ModelMapper mapper;

    public RestauranteService(RestauranteRepository repository, ModelMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Cadastra um novo restaurante.
     *
     * @param dto Dados do restaurante.
     * @return DTO do restaurante cadastrado.
     */
    @Transactional
    public RestauranteResponseDTO cadastrar(RestauranteDTO dto){
        if(repository.existsByNome(dto.getNome())){
            throw new BusinessException("Restaurante com esse nome já cadastrado.");
        }

        Restaurante r = mapper.map(dto, Restaurante.class);
        r.setAtivo(true);
        r.setAvaliacao(BigDecimal.ZERO);
        Restaurante salvo = repository.save(r);
        return mapper.map(salvo, RestauranteResponseDTO.class);
    }

    /**
     * Lista todos os restaurantes ativos.
     *
     * @return Lista de restaurantes.
     */
    public List<RestauranteResponseDTO> listarAtivos(){
        return repository.findByAtivoTrue()
        .stream()
        .map(r -> mapper.map(r, RestauranteResponseDTO.class))
        .toList();
    }

    /**
     * Busca restaurantes ativos por categoria.
     *
     * @param categoria Categoria do restaurante.
     * @return Lista de restaurantes.
     */
    public List<RestauranteResponseDTO> buscarPorCategoria(String categoria){
        return repository.findByCategoriaAndAtivoTrue(categoria)
        .stream()
        .map(c -> mapper.map(c, RestauranteResponseDTO.class))
        .toList();
    }

    /**
     * Busca um restaurante pelo ID.
     *
     * @param id ID do restaurante.
     * @return DTO do restaurante.
     */
    public RestauranteResponseDTO buscarPorId(Long id){
        Restaurante r = repository.findById(id)
        .orElseThrow(()-> new EntityNotFoundException("Restaurante não encontrado."));
        return mapper.map(r, RestauranteResponseDTO.class);
    }

    /**
     * Ativa ou inativa um restaurante.
     *
     * @param id ID do restaurante.
     * @return DTO do restaurante atualizado.
     */
    @Transactional
    public RestauranteResponseDTO toggle(Long id){
        Restaurante restaurante = repository.findById(id)
        .orElseThrow(()-> new EntityNotFoundException("Restaurante não encontrado."));

        restaurante.setAtivo(!restaurante.isAtivo());

        return mapper.map(restaurante, RestauranteResponseDTO.class);
    } 

    
}
