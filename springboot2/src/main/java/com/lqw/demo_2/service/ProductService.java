package com.lqw.demo_2.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.entity.Product;
import com.lqw.demo_2.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class ProductService {

    @Resource
    private ProductMapper productMapper;

    public boolean addProduct(Product product) {
        return productMapper.insert(product) > 0;
    }

    public Page<Product> getProductPage(int current, int size) {
        Page<Product> page = new Page<>(current, size);
        return productMapper.selectPage(page, null);
    }

    public Product getProductById(Long id) {
        return productMapper.selectById(id);
    }

    public boolean updateProduct(Product product) {
        return productMapper.updateById(product) > 0;
    }

    public boolean deleteProduct(Long id) {
        return productMapper.deleteById(id) > 0;
    }
}
