package com.arpit.ecommerce.service;

import com.arpit.ecommerce.dto.response.InventoryResponseDTO;
import com.arpit.ecommerce.entity.Inventory;
import com.arpit.ecommerce.entity.Product;
import com.arpit.ecommerce.exception.InsufficientStockException;
import com.arpit.ecommerce.repository.InventoryRepository;
import com.arpit.ecommerce.exception.InvalidReleaseOperationException;
import com.arpit.ecommerce.exception.InvalidSaleOperationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void getLowStockInventoryReturnsProductsAtOrBelowThreshold() {
        Product product = new Product();
        product.setId(12L);
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setAvailableStock(3);
        inventory.setReservedStock(2);
        when(inventoryRepository.findByAvailableStockLessThanEqual(5))
                .thenReturn(List.of(inventory));

        List<InventoryResponseDTO> results = inventoryService.getLowStockInventory(5);

        assertEquals(1, results.size());
        assertEquals(12L, results.get(0).getProductId());
        assertEquals(3, results.get(0).getAvailableStock());
        assertEquals(2, results.get(0).getReservedStock());
        verify(inventoryRepository).findByAvailableStockLessThanEqual(5);
    }

    @Test
    void getLowStockInventoryIncludesZeroStockWhenThresholdIsZero() {
        Product product = new Product();
        product.setId(18L);
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setAvailableStock(0);
        inventory.setReservedStock(4);
        when(inventoryRepository.findByAvailableStockLessThanEqual(0))
                .thenReturn(List.of(inventory));

        List<InventoryResponseDTO> results = inventoryService.getLowStockInventory(0);

        assertEquals(1, results.size());
        assertEquals(18L, results.get(0).getProductId());
        assertEquals(0, results.get(0).getAvailableStock());
        assertEquals(4, results.get(0).getReservedStock());
        verify(inventoryRepository).findByAvailableStockLessThanEqual(0);
    }

    @Test
    void getLowStockInventoryReturnsEmptyListWhenNoProductsMatch() {
        when(inventoryRepository.findByAvailableStockLessThanEqual(3))
                .thenReturn(List.of());

        List<InventoryResponseDTO> results = inventoryService.getLowStockInventory(3);

        assertEquals(0, results.size());
        verify(inventoryRepository).findByAvailableStockLessThanEqual(3);
    }

    @Test
    void getLowStockInventoryRejectsNullThreshold() {
        assertThrows(InsufficientStockException.class,
                () -> inventoryService.getLowStockInventory(null));
        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void getLowStockInventoryRejectsNegativeThreshold() {
        assertThrows(InsufficientStockException.class,
                () -> inventoryService.getLowStockInventory(-1));
        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void setAvailableStockRejectsNullValue() {
        assertThrows(InsufficientStockException.class,
                () -> inventoryService.setAvailableStock(1L, null));
    }

    @Test
    void setAvailableStockRejectsNegativeValue() {
        assertThrows(InsufficientStockException.class,
                () -> inventoryService.setAvailableStock(1L, -1));
    }

    @Test
    void reserveStockRejectsZeroQuantity() {
        assertThrows(InsufficientStockException.class,
                () -> inventoryService.setReserveStock(1L, 0));
    }

    @Test
    void reserveStockRejectsNegativeQuantity() {
        assertThrows(InsufficientStockException.class,
                () -> inventoryService.setReserveStock(1L, -1));
    }

    @Test
    void releaseReserveStockRejectsZeroQuantity() {
        assertThrows(InvalidReleaseOperationException.class,
                () -> inventoryService.releaseReserveStock(1L, 0));
    }

    @Test
    void releaseReserveStockRejectsNegativeQuantity() {
        assertThrows(InvalidReleaseOperationException.class,
                () -> inventoryService.releaseReserveStock(1L, -1));
    }

    @Test
    void completeSaleRejectsZeroQuantity() {
        assertThrows(InvalidSaleOperationException.class,
                () -> inventoryService.completeSale(1L, 0));
    }

    @Test
    void completeSaleRejectsNegativeQuantity() {
        assertThrows(InvalidSaleOperationException.class,
                () -> inventoryService.completeSale(1L, -1));
    }
}
