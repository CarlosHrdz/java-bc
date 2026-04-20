package com.carloshrdz.demo.client.application;

import com.carloshrdz.demo.client.api.ClientResponse;
import com.carloshrdz.demo.client.api.CreateClientRequest;
import com.carloshrdz.demo.client.domain.Client;
import com.carloshrdz.demo.client.domain.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public ClientResponse create(CreateClientRequest request) {
        if (clientRepository.existsByEmail(request.email())) {
            throw new DuplicateClientEmailException(request.email());
        }

        Client client = new Client(request.firstName(), request.lastName(), request.email());
        Client savedClient = clientRepository.save(client);
        return toResponse(savedClient);
    }

    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
        return toResponse(client);
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getEmail()
        );
    }
}
