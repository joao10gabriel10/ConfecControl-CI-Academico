package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ClienteRequestDTO;
import com.confeccontrol.dto.response.ClienteResponseDTO;
import com.confeccontrol.model.Cliente;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequestDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setNome(dto.getNome());
        cliente.setTelefone(dto.getTelefone());
        cliente.setEmail(dto.getEmail());
        return cliente;
    }

    public void updateEntity(Cliente cliente, ClienteRequestDTO dto) {
        cliente.setNome(dto.getNome());
        cliente.setTelefone(dto.getTelefone());
        cliente.setEmail(dto.getEmail());
    }

    public ClienteResponseDTO toResponse(Cliente cliente) {
        return new ClienteResponseDTO(
            cliente.getIdCliente(),
            cliente.getNome(),
            cliente.getTelefone(),
            cliente.getEmail()
        );
    }
}