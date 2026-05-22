package com.example.btthss08.repository;

import com.example.btthss08.entity.Product;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);

    @Query("select p.quantity from Product p where p.sku = :sku")
    Optional<Integer> findQuantityBySku(@Param("sku") String sku);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Product p set p.quantity = p.quantity + :quantity where p.sku = :sku")
    int increaseQuantity(@Param("sku") String sku, @Param("quantity") Integer quantity);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Product p
            set p.quantity = p.quantity - :quantity
            where p.sku = :sku and p.quantity >= :quantity
            """)
    int decreaseQuantityIfEnoughStock(@Param("sku") String sku, @Param("quantity") Integer quantity);

    @Query("select coalesce(sum(p.quantity), 0) from Product p")
    Long sumQuantity();

    @Query("select coalesce(sum(p.quantity * p.price), 0) from Product p")
    Double sumInventoryValue();
}
