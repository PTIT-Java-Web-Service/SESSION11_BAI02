package com.example.warehouse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void addStockHappyPath() {
        ProductService.Product product = new ProductService.Product("P1", 10);
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        int newStock = productService.updateStock("P1", 5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository).save(product);
    }

    @Test
    void subtractStockHappyPath() {
        ProductService.Product product = new ProductService.Product("P2", 20);
        when(productRepository.findById("P2")).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        int newStock = productService.updateStock("P2", -5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository).save(product);
    }

    @Test
    void subtractMoreThanAvailableThrows() {
        ProductService.Product product = new ProductService.Product("P3", 5);
        when(productRepository.findById("P3")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P3", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        verify(productRepository, never()).save(any());
    }

    @Test
    void productNotFoundThrows() {
        when(productRepository.findById("P99")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P99", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P99");

        verify(productRepository, never()).save(any());
    }

    @Test
    void saveCalledAfterUpdate() {
        ProductService.Product product = new ProductService.Product("P4", 30);
        when(productRepository.findById("P4")).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        productService.updateStock("P4", 10);

        verify(productRepository).save(product);
    }

    @Test
    void saveNotCalledOnError() {
        ProductService.Product product = new ProductService.Product("P5", 2);
        when(productRepository.findById("P5")).thenReturn(Optional.of(product));

        try {
            productService.updateStock("P5", -10);
        } catch (IllegalArgumentException ignored) {
        }

        verify(productRepository, never()).save(any());
    }
}
