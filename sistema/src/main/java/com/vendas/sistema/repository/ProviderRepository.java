package com.vendas.sistema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.vendas.sistema.models.Provider;

public interface ProviderRepository extends JpaRepository<Provider, Long> {

}