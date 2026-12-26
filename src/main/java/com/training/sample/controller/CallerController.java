package com.training.sample.controller;

import com.training.sample.Entity.Product;
import com.training.sample.dto.ProductDTO;
import com.training.sample.service.ProductService;

import com.training.sample.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
    @Operation(tags = OpenApiConfig.TAG_REMOTE, summary = "Fetch a greeting from the downstream service",
            description = "Forwards to `GET {target.service.url}/hello`.")
    @ApiResponse(responseCode = "200", description = "Greeting text")
    @GetMapping("/hello")
    public String hello() {
        return restTemplate.getForObject(targetUrl + "/hello", String.class);
    }

    // 2) GET one object (JSON -> Product)
    // GET /caller/products/1 -> GET http://localhost:8091/products/1
    @Operation(tags = OpenApiConfig.TAG_REMOTE, summary = "Get a product from the downstream service",
            description = "Forwards to `GET {target.service.url}/products/{id}`.")
    @ApiResponse(responseCode = "200", description = "The product")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @GetMapping("/products/{id}")
    public ProductDTO getProduct(
            @PathVariable @Positive(message = "Product id must be a positive number") Long id) {
        return restTemplate.getForObject(targetUrl + "/products/" + id, ProductDTO.class);
    }

    // 3) GET a list (JSON array -> Product[])
    // GET /caller/products -> GET http://localhost:8091/products
    @Operation(tags = OpenApiConfig.TAG_REMOTE, summary = "List products from the downstream service",
            description = "Forwards to `GET {target.service.url}/products`.")
    @ApiResponse(responseCode = "200", description = "Products (empty list if none)")
    @GetMapping("/products")
    public List<ProductDTO> getAllProducts() {
        ProductDTO[] products = restTemplate.getForObject(targetUrl + "/products", ProductDTO[].class);
        return products == null ? List.of() : Arrays.asList(products);
    }

    // 4) POST a body and read the response
    // POST /caller/products  Body: {"name":"Laptop","price":55000}
    //   -> POST http://localhost:8091/products
    @Operation(tags = OpenApiConfig.TAG_REMOTE, summary = "Create a product in the downstream service",
            description = "Forwards the body to `POST {target.service.url}/products`.")
    @ApiResponse(responseCode = "200", description = "The product as returned by the downstream service")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @PostMapping("/products")
    public ProductDTO createProduct(@Valid @RequestBody ProductDTO product) {
        return restTemplate.postForObject(targetUrl + "/products", product, ProductDTO.class);
    }

    // 5) Same GET, but with ResponseEntity so you can see the status code / headers too
    @Operation(tags = OpenApiConfig.TAG_REMOTE, summary = "Get a product, relaying the downstream status and headers",
            description = "Same as `GET /caller/products/{id}` but returns the downstream `ResponseEntity` as-is.")
    @ApiResponse(responseCode = "200", description = "The product")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @GetMapping("/products/{id}/full")
    public ResponseEntity<ProductDTO> getProductWithStatus(
            @PathVariable @Positive(message = "Product id must be a positive number") Long id) {
        ResponseEntity<ProductDTO> response =
                restTemplate.getForEntity(targetUrl + "/products/" + id, ProductDTO.class);
        System.out.println("Status from target service: " + response.getStatusCode());
        return response;
    }


    @Operation(tags = OpenApiConfig.TAG_PRODUCTS, summary = "Create a product in the local database",
            description = "Omit `id`; the database generates it.")
    @ApiResponse(responseCode = "201", description = "Product created (empty body)", content = @Content)
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @PostMapping("/createProduct")
    @ResponseStatus(HttpStatus.CREATED)
    public void Createproducts(@Valid @RequestBody ProductDTO productDTO) {
        productService.CreateProduct(productDTO);
    }


    @Operation(tags = OpenApiConfig.TAG_PRODUCTS, summary = "List all local products")
    @ApiResponse(responseCode = "200", description = "All products")
    @GetMapping("/ListofProducts")
    public ResponseEntity<List<Product>> listofProducts() {
        return ResponseEntity.ok(productService.ListofProducts());
    }

    @Operation(tags = OpenApiConfig.TAG_PRODUCTS, summary = "Get a local product by id")
    @ApiResponse(responseCode = "200", description = "The product")
    @ApiResponse(responseCode = "400", description = "Validation failed (see `errors` map)", content = @Content)
    @GetMapping("/listProductsById")
    public Product listProductsbyId(
            @RequestParam
            @NotNull(message = "Product id is required")
            @Positive(message = "Product id must be a positive number") Long id) {
        return productService.listProductsById(id);
    }

}
