package com.training.sample.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.training.sample.Entity.Product;

public interface Products extends JpaRepository<Product,Long>{




}


