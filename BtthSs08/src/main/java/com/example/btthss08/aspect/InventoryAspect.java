package com.example.btthss08.aspect;

import com.example.btthss08.entity.InventoryLog;
import com.example.btthss08.repository.InventoryLogRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class InventoryAspect {

    private final InventoryLogRepository inventoryLogRepository;

    @Before("execution(* com.example.btthss08.service.ProductService.deleteProduct(..)) && args(id, username, role)")
    public void checkAdminBeforeDelete(Long id, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Only ADMIN can delete product");
        }
    }

    @AfterReturning("execution(* com.example.btthss08.service.ProductService.stockIn(..)) && args(sku, quantity, username, role)")
    public void logStockIn(String sku, Integer quantity, String username, String role) {
        saveInventoryLog(username, "STOCK_IN", sku, quantity);
    }

    @AfterReturning("execution(* com.example.btthss08.service.ProductService.stockOut(..)) && args(sku, quantity, username, role)")
    public void logStockOut(String sku, Integer quantity, String username, String role) {
        saveInventoryLog(username, "STOCK_OUT", sku, quantity);
    }

    @Around("execution(* com.example.btthss08.service.ProductService.inspectInventory(..)) && args(username, role)")
    public Object trackInspectInventoryTime(ProceedingJoinPoint joinPoint, String username, String role) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMillis = (System.nanoTime() - startTime) / 1_000_000;
            System.out.println("inspectInventory executed in " + elapsedMillis + " ms");
        }
    }

    private void saveInventoryLog(String username, String action, String sku, Integer quantity) {
        LocalDateTime timestamp = LocalDateTime.now();
        String detail = "[%s] - User: %s performed %s successfully. Quantity changed: %d"
                .formatted(timestamp, username, action, quantity);
        inventoryLogRepository.save(new InventoryLog(null, timestamp, username, action, detail));
    }
}
