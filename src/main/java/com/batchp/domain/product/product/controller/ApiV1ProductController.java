package com.batchp.domain.product.product.controller;

import com.batchp.domain.product.product.dto.ProductDto;
import com.batchp.domain.product.product.entity.Product;
import com.batchp.domain.product.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ApiV1ProductController {
    private ProductService productService;

    @GetMapping
    @Transactional(readOnly = true)
    public List<ProductDto> getItems() {
        List<Product> items = productService.findAll();

        return items.stream()
                .map(ProductDto::new)
                .toList();
    }

    /*@GetMapping
    @Transactional(readOnly = true)
    public List<ItemDto> getItems() {
        List<Item> items = itemService.findAll();

        return items.stream()
                .map(ItemDto::new)
                .toList();
    }
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public List<ItemDto> getItem() {
        List<Item> items = itemService.findAll();

        return items.stream()
                .map(ItemDto::new)
                .toList();
    }*/
}
