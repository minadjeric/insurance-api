package com.minadjeric.insurance.service;

import com.minadjeric.insurance.dto.PolicyRequest;
import com.minadjeric.insurance.exception.ResourceNotFoundException;
import com.minadjeric.insurance.model.Client;
import com.minadjeric.insurance.model.Policy;
import com.minadjeric.insurance.repository.ClientRepository;
import com.minadjeric.insurance.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final ClientRepository clientRepository;

    public PolicyService(PolicyRepository policyRepository, ClientRepository clientRepository) {
        this.policyRepository = policyRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Policy> findAll() {
        return policyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Policy findById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));
    }

    @Transactional(readOnly = true)
    public List<Policy> findByClientId(Long clientId) {
        requireClient(clientId);
        return policyRepository.findByClientId(clientId);
    }

    public Policy create(PolicyRequest request) {
        Client client = requireClient(request.clientId());
        Policy policy = new Policy(request.policyNumber(), request.type(), request.premium(),
                request.startDate(), request.endDate(), client);
        return policyRepository.save(policy);
    }

    public Policy update(Long id, PolicyRequest request) {
        Policy existing = findById(id);
        Client client = requireClient(request.clientId());
        existing.setPolicyNumber(request.policyNumber());
        existing.setType(request.type());
        existing.setPremium(request.premium());
        existing.setStartDate(request.startDate());
        existing.setEndDate(request.endDate());
        existing.setClient(client);
        return policyRepository.save(existing);
    }

    public void delete(Long id) {
        Policy existing = findById(id);
        policyRepository.delete(existing);
    }

    private Client requireClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
    }
}
