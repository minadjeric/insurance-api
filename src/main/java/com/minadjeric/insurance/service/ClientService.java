package com.minadjeric.insurance.service;

import com.minadjeric.insurance.dto.ClientResponse;
import com.minadjeric.insurance.exception.ResourceNotFoundException;
import com.minadjeric.insurance.model.Client;
import com.minadjeric.insurance.model.ClientTier;
import com.minadjeric.insurance.model.Policy;
import com.minadjeric.insurance.repository.ClientRepository;
import com.minadjeric.insurance.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final PolicyRepository policyRepository;

    public ClientService(ClientRepository clientRepository, PolicyRepository policyRepository) {
        this.clientRepository = clientRepository;
        this.policyRepository = policyRepository;
    }

    /** A client whose policies' premiums add up to more than this amount is a GOLD client. */
    public static final BigDecimal GOLD_PREMIUM_THRESHOLD = new BigDecimal("500");

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findResponseById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    public ClientResponse create(Client client) {
        client.setId(null);
        return toResponse(clientRepository.save(client));
    }

    public ClientResponse update(Long id, Client updated) {
        Client existing = findById(id);
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setDateOfBirth(updated.getDateOfBirth());
        return toResponse(clientRepository.save(existing));
    }

    private ClientResponse toResponse(Client client) {
        BigDecimal totalPremium = policyRepository.findByClientId(client.getId()).stream()
                .map(Policy::getPremium)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        ClientTier tier = totalPremium.compareTo(GOLD_PREMIUM_THRESHOLD) > 0
                ? ClientTier.GOLD
                : ClientTier.STANDARD;
        return new ClientResponse(client.getId(), client.getFirstName(), client.getLastName(),
                client.getEmail(), client.getDateOfBirth(), totalPremium, tier);
    }

    public void delete(Long id) {
        Client existing = findById(id);
        if (policyRepository.existsByClientId(id)) {
            throw new IllegalStateException(
                    "Client with id " + id + " has existing policies and cannot be deleted");
        }
        clientRepository.delete(existing);
    }
}
