package com.confeccontrol.service;

import java.util.List;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import com.confeccontrol.repository.CadastroVinculosRepository;

import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import com.confeccontrol.exception.DatabaseException;

import com.confeccontrol.dto.request.ClienteRequestDTO;
import com.confeccontrol.dto.response.ClienteResponseDTO;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ClienteMapper;
import com.confeccontrol.model.Cliente;
import com.confeccontrol.repository.ClienteRepository;

@Service
public class ClienteService {

    private final CadastroVinculosRepository vinculos;

    private final ClienteRepository repository;
    private final ClienteMapper mapper;
    private final ClienteCadastroValidator cadastroValidator;

    public ClienteService(
            ClienteRepository repository,
            ClienteMapper mapper,
            CadastroVinculosRepository vinculos,
            ClienteCadastroValidator cadastroValidator) {
        this.repository = repository;
        this.vinculos = vinculos;
        this.mapper = mapper;
        this.cadastroValidator = cadastroValidator;
    }

    public List<ClienteResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ClienteResponseDTO buscarPorId(Integer id) {
        Cliente cliente = buscarEntidadePorId(id);
        return mapper.toResponse(cliente);
    }

    public List<ClienteResponseDTO> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }

        String termoBusca = termo.trim();

        if (termoBusca.matches("[0-9() .+\\s-]+") && !ClienteCadastroValidator.digitosTelefone(termoBusca).isEmpty()) {
            String digits = ClienteCadastroValidator.digitosTelefone(termoBusca);
            String lower = termoBusca.toLowerCase(java.util.Locale.ROOT);
            // Compatível com telefones legados formatados e novos valores só com dígitos.
            return repository.findAll().stream().filter(cliente ->
                    ClienteCadastroValidator.digitosTelefone(cliente.getTelefone()).contains(digits)
                    || (cliente.getNome() != null && cliente.getNome().toLowerCase(java.util.Locale.ROOT).contains(lower))
                    || (cliente.getEmail() != null && cliente.getEmail().toLowerCase(java.util.Locale.ROOT).contains(lower)))
                    .map(mapper::toResponse).toList();
        }

        return repository
                .findByNomeContainingIgnoreCaseOrTelefoneContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        termoBusca,
                        termoBusca,
                        termoBusca)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteResponseDTO salvar(ClienteRequestDTO requestDTO) {
        requestDTO = cadastroValidator.validar(requestDTO, null);
        Cliente cliente = mapper.toEntity(requestDTO);
        Cliente clienteSalvo = repository.save(cliente);

        return mapper.toResponse(clienteSalvo);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteResponseDTO atualizar(
            Integer id,
            ClienteRequestDTO requestDTO) {

        Cliente cliente = buscarEntidadeParaAtualizacao(id);

        requestDTO = cadastroValidator.validar(requestDTO, cliente);

        if (!Objects.equals(cliente.getNome(), requestDTO.getNome()) && vinculos.clientePossuiPedidos(id)) {
            throw new DatabaseException("Cliente com pedidos vinculados não permite alterar o nome. Telefone e e-mail podem ser corrigidos.");
        }
        mapper.updateEntity(cliente, requestDTO);

        Cliente clienteAtualizado = repository.save(cliente);

        return mapper.toResponse(clienteAtualizado);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        Cliente cliente = buscarEntidadeParaAtualizacao(id);
        if (vinculos.clientePossuiPedidos(id)) {
            throw new DatabaseException("Não é possível excluir o cliente, pois existem pedidos vinculados.");
        }
        try {
            repository.delete(cliente);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException("Não é possível excluir o cliente, pois existem registros vinculados.", exception);
        }
    }

    private Cliente buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente não encontrado com o id: " + id));
    }

    private Cliente buscarEntidadeParaAtualizacao(Integer id) {
        return repository.findByIdForUpdate(id).orElseThrow(() ->
                new ResourceNotFoundException("Registro não encontrado com o id: " + id));
    }
}
