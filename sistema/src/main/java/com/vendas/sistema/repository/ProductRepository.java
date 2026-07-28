package com.vendas.sistema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.vendas.sistema.models.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}
