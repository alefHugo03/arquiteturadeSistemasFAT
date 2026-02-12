package com.deliverytech.delivery_api.service;

import java.math.BigDecimal;
import java.util.List;

import com.deliverytech.delivery_api.dto.requests.RestauranteDTO;
import com.deliverytech.delivery_api.dto.responses.RestauranteResponseDTO;
import com.deliverytech.delivery_api.exception.BusinessException;
import jakarta.transaction.Transactional;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;

import com.deliverytech.delivery_api.model.Restaurante;
import com.deliverytech.delivery_api.repository.RestauranteRepository;

@Service
public class RestauranteService {
    private final RestauranteRepository repository;
    private final ModelMapper modelMapper;

    public RestauranteService(RestauranteRepository repository, ModelMapper modelMapper) {
        this.repository = repository;
        this.modelMapper = modelMapper;
    }
    @Transactional
    public RestauranteResponseDTO cadastrar(RestauranteDTO dto){
        if(repository.existsByNome(dto.getNome())){
            throw new BusinessException("Restaurante com esse nome já cadastrado.");
        }

        Restaurante r = modelMapper.map(dto, Restaurante.class);
        r.setAtivo(true);
        r.setAvaliacao(BigDecimal.ZERO);
        Restaurante salvo = repository.save(r);
        return modelMapper.map(salvo, RestauranteResponseDTO.class);
    }

    public List<Restaurante> listarAtivos(){
        return repository.findByAtivoTrue();
    }

    public List<Restaurante> buscarPorCategoria(String categoria){
        return repository.findByCategoriaAndAtivoTrue(categoria);
    }

    public Restaurante buscarPorId(@NonNull Long id){
        return repository.findById(id)
        .orElseThrow(()-> new IllegalArgumentException("Restaurante não encontrado."));
    }

    public void desativar(@NonNull Long id){
        Restaurante restaurante =  buscarPorId(id);
        restaurante.setAtivo(false);
        repository.save(restaurante);
    }
}
