package com.example.btthss08.service;

import com.example.btthss08.dto.InventoryInspectionResponse;

public interface ProductService {

    void stockIn(String sku, Integer quantity, String username, String role);

    void stockOut(String sku, Integer quantity, String username, String role);

    InventoryInspectionResponse inspectInventory(String username, String role);

    void deleteProduct(Long id, String username, String role);
}
