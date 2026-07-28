package com.vendas.sistema.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.vendas.sistema.models.EntryItem;

public interface EntryItemRepository extends JpaRepository<EntryItem, Long> {
	@Query("SELECT e FROM EntryItem e WHERE e.entry.id = ?1")
	List<EntryItem>searchForEntry(Long id);
}
