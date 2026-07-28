package com.vendas.sistema.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vendas.sistema.models.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {

}
