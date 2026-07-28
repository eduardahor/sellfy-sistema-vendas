package com.vendas.sistema.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.vendas.sistema.models.SaleItem;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
	@Query("SELECT e FROM SaleItem e WHERE e.sale.id = ?1")
	List<SaleItem> searchForSale(Long id);
}
