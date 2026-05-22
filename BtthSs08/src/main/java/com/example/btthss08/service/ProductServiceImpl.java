package com.example.btthss08.service;

import com.example.btthss08.dto.InventoryInspectionResponse;
import com.example.btthss08.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public void stockIn(String sku, Integer quantity, String username, String role) {
        int updatedRows = productRepository.increaseQuantity(sku, quantity);
        if (updatedRows == 0) {
            throw new RuntimeException("Product not found with sku: " + sku);
        }
    }

    @Override
    public void stockOut(String sku, Integer quantity, String username, String role) {
        if (!productRepository.existsBySku(sku)) {
            throw new RuntimeException("Product not found with sku: " + sku);
        }

        int updatedRows = productRepository.decreaseQuantityIfEnoughStock(sku, quantity);
        if (updatedRows == 0) {
            throw new RuntimeException("Insufficient stock for sku: " + sku);
        }
    }

    @Override
    public InventoryInspectionResponse inspectInventory(String username, String role) {
        return new InventoryInspectionResponse(
                productRepository.sumQuantity(),
                productRepository.sumInventoryValue()
        );
    }

    @Override
    public void deleteProduct(Long id, String username, String role) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
}
