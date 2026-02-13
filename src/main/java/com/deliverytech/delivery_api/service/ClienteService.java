package com.deliverytech.delivery_api.service;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deliverytech.delivery_api.dto.requests.ClienteDTO;
import com.deliverytech.delivery_api.dto.responses.ClienteResponseDTO;
import com.deliverytech.delivery_api.exceptions.BusinessException;
import com.deliverytech.delivery_api.exceptions.EntityNotFoundException;
import com.deliverytech.delivery_api.model.Cliente;
import com.deliverytech.delivery_api.repository.ClienteRepository;




/**
 * Serviço responsável pelo gerenciamento de Clientes.
 */
@Service
@Transactional
public class ClienteService {
    private final ClienteRepository repository;
    private final ModelMapper mapper;

    public ClienteService(ClienteRepository repository, ModelMapper mapper){
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Cadastra um novo cliente.
     *
     * @param dto Dados do cliente.
     * @return DTO do cliente cadastrado.
     */
    public ClienteResponseDTO cadastrar(ClienteDTO dto){
        if( repository.existsByEmail(dto.getEmail())){
            throw new BusinessException("E-mail já cadastrado.");
        }

        Cliente cliente = mapper.map(dto, Cliente.class);

        cliente.setAtivo(true);
        cliente.setDataCadastro(LocalDateTime.now());

        Cliente salvo = repository.save(cliente);

        return mapper.map(salvo, ClienteResponseDTO.class);
    }


    /**
     * Lista todos os clientes ativos.
     *
     * @return Lista de clientes.
     */
    public List<ClienteResponseDTO> listarAtivos(){
        return repository.findByAtivoTrue()
        .stream()
        .map(clientes -> mapper.map(clientes, ClienteResponseDTO.class))
        .toList();
    }

    /**
     * Busca clientes por parte do nome.
     *
     * @param nome Nome ou parte do nome.
     * @return Lista de clientes encontrados.
     */
    public List<ClienteResponseDTO> buscarPorNome(String nome){
        return repository.findByNomeContainingIgnoreCase(nome)
        .stream()
        .map(cliente -> mapper.map(cliente, ClienteResponseDTO.class))
        .toList();
    }

    /**
     * Busca um cliente pelo ID.
     *
     * @param id ID do cliente.
     * @return DTO do cliente.
     */
    public ClienteResponseDTO buscarPorId(Long id){
        Cliente cliente = repository.findById(id)
            .orElseThrow(()-> new EntityNotFoundException("Cliente não encontrado"));
            return mapper.map(cliente, ClienteResponseDTO.class);
    }

    /**
     * Atualiza os dados de um cliente existente.
     *
     * @param id ID do cliente.
     * @param dto Novos dados do cliente.
     * @return DTO do cliente atualizado.
     */
    public ClienteResponseDTO atualizar(Long id, ClienteDTO dto){
        Cliente cliente = repository.findById(id)
            .orElseThrow(()-> new EntityNotFoundException("Cliente não encontrado"));

        if (!cliente.getEmail().equals(dto.getEmail()) && repository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("E-mail já cadastrado.");
        }

        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        cliente.setEndereco(dto.getEndereco());
        
        Cliente salvo = repository.save(cliente);
        return mapper.map(salvo, ClienteResponseDTO.class);
    }

    /**
     * Ativa ou inativa um cliente (Toggle).
     * @param id ID do cliente.
     */
    @Transactional
    public ClienteResponseDTO toggleAtivo(Long id){
        Cliente cliente = repository.findById(id)
            .orElseThrow(()-> new EntityNotFoundException("Cliente não encontrado"));

        cliente.setAtivo(!cliente.isAtivo());
        return mapper.map(cliente, ClienteResponseDTO.class);
    }
    
    
}