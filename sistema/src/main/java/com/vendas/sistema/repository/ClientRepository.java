package com.vendas.sistema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.vendas.sistema.models.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

}