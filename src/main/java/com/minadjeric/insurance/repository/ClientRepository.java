package com.minadjeric.insurance.repository;

import com.minadjeric.insurance.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
