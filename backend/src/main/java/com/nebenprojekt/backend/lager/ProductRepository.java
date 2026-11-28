package com.nebenprojekt.backend.lager;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select p from Product p left join fetch p.stock order by p.articleNumber")
    List<Product> findAllWithStock();
}
