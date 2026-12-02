package com.minadjeric.insurance.controller;

import com.minadjeric.insurance.dto.ClientResponse;
import com.minadjeric.insurance.model.Client;
import com.minadjeric.insurance.model.Policy;
import com.minadjeric.insurance.service.ClientService;
import com.minadjeric.insurance.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final PolicyService policyService;

    public ClientController(ClientService clientService, PolicyService policyService) {
        this.clientService = clientService;
        this.policyService = policyService;
    }

    @GetMapping
    public List<ClientResponse> getAll() {
        return clientService.findAll();
    }

    @GetMapping("/{id}")
    public ClientResponse getById(@PathVariable Long id) {
        return clientService.findResponseById(id);
    }

    @GetMapping("/{id}/policies")
    public List<Policy> getPolicies(@PathVariable Long id) {
        return policyService.findByClientId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@Valid @RequestBody Client client) {
        return clientService.create(client);
    }

    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody Client client) {
        return clientService.update(id, client);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        clientService.delete(id);
    }
}
