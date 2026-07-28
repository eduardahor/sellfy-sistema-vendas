package com.vendas.sistema.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vendas.sistema.models.Entry;

public interface EntryRepository extends JpaRepository<Entry, Long> {

}
