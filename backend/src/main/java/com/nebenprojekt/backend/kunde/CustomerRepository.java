package com.nebenprojekt.backend.kunde;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    default List<Customer> findAllSorted() {
        return findAll(Sort.by("name"));
    }
}
