package com.training.sample.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.training.sample.Entity.Product;
import com.training.sample.Repository.Products;
import com.training.sample.dto.ProductDTO;


@Service
public class ProductService {


    private final Products products;


    public ProductService(Products products) {

        this.products = products;
    }

    public void CreateProduct(ProductDTO productDTO) {

        Product product = new Product();
        product.setName(productDTO.getName());

        product.setPrice(productDTO.getPrice());

        products.save(product);

    }


    public List<Product> ListofProducts() {

        return products.findAll();

    }


    public Product listProductsById(Long id) {

        return products.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }




}
