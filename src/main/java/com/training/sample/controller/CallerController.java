package com.training.sample.controller;

import com.training.sample.Entity.Product;
import com.training.sample.dto.ProductDTO;
import com.training.sample.service.ProductService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

// This service CALLS the other service (target.service.url) using RestTemplate
// @Validated enables constraint checks on @PathVariable / @RequestParam arguments;
// @Valid on a @RequestBody triggers the DTO field constraints.
@Validated
@RestController
@RequestMapping("/caller")
public class CallerController {

    private final RestTemplate restTemplate;
    private final String targetUrl;

    private final ProductService productService;

    public CallerController(RestTemplate restTemplate,
                            @Value("${target.service.url}") String targetUrl, ProductService productService) {
        this.restTemplate = restTemplate;
        this.targetUrl = targetUrl;
        this.productService = productService;
    }

    // 1) GET a plain String
    // GET /caller/hello -> GET http://localhost:8091/hello
    @GetMapping("/hello")
    public String hello() {
        return restTemplate.getForObject(targetUrl + "/hello", String.class);
    }

    // 2) GET one object (JSON -> Product)
    // GET /caller/products/1 -> GET http://localhost:8091/products/1
    @GetMapping("/products/{id}")
    public ProductDTO getProduct(
            @PathVariable @Positive(message = "Product id must be a positive number") Long id) {
        return restTemplate.getForObject(targetUrl + "/products/" + id, ProductDTO.class);
    }

    // 3) GET a list (JSON array -> Product[])
    // GET /caller/products -> GET http://localhost:8091/products
    @GetMapping("/products")
    public List<ProductDTO> getAllProducts() {
        ProductDTO[] products = restTemplate.getForObject(targetUrl + "/products", ProductDTO[].class);
        return products == null ? List.of() : Arrays.asList(products);
    }

    // 4) POST a body and read the response
    // POST /caller/products  Body: {"name":"Laptop","price":55000}
    //   -> POST http://localhost:8091/products
    @PostMapping("/products")
    public ProductDTO createProduct(@Valid @RequestBody ProductDTO product) {
        return restTemplate.postForObject(targetUrl + "/products", product, ProductDTO.class);
    }

    // 5) Same GET, but with ResponseEntity so you can see the status code / headers too
    @GetMapping("/products/{id}/full")
    public ResponseEntity<ProductDTO> getProductWithStatus(
            @PathVariable @Positive(message = "Product id must be a positive number") Long id) {
        ResponseEntity<ProductDTO> response =
                restTemplate.getForEntity(targetUrl + "/products/" + id, ProductDTO.class);
        System.out.println("Status from target service: " + response.getStatusCode());
        return response;
    }


    @PostMapping("/createProduct")
    @ResponseStatus(HttpStatus.CREATED)
    public void Createproducts(@Valid @RequestBody ProductDTO productDTO) {
        productService.CreateProduct(productDTO);
    }


    @GetMapping("/ListofProducts")
    public ResponseEntity<List<Product>> listofProducts() {
        return ResponseEntity.ok(productService.ListofProducts());
    }

    @GetMapping("/listProductsById")
    public Product listProductsbyId(
            @RequestParam
            @NotNull(message = "Product id is required")
            @Positive(message = "Product id must be a positive number") Long id) {
        return productService.listProductsById(id);
    }

}
