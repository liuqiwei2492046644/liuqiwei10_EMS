package com.lqw.demo_2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.common.Result;
import com.lqw.demo_2.entity.Product;
import com.lqw.demo_2.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/add")
    public Result<String> addProduct(@RequestParam("name") String name,
                                     @RequestParam("price") Double price,
                                     @RequestParam("stock") Integer stock,
                                     @RequestParam("description") String description,
                                     @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return Result.error("图片不能为空");
        }

        String imagePath = saveImage(file);
        if (imagePath == null) {
            return Result.error("图片上传失败");
        }

        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        product.setDescription(description);
        product.setImageUrl(imagePath);

        boolean success = productService.addProduct(product);

        if (success) {
            return Result.success("添加商品成功");
        } else {
            return Result.error("添加商品失败");
        }
    }

    @PutMapping("/update")
    public Result<String> updateProduct(@RequestParam("id") Long id,
                                        @RequestParam("name") String name,
                                        @RequestParam("price") Double price,
                                        @RequestParam("stock") Integer stock,
                                        @RequestParam("description") String description,
                                        @RequestParam(value = "file", required = false) MultipartFile file) {

        Product product = productService.getProductById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }

        if (file != null && !file.isEmpty()) {
            deleteImage(product.getImageUrl());
            String imagePath = saveImage(file);
            if (imagePath == null) {
                return Result.error("图片上传失败");
            }
            product.setImageUrl(imagePath);
        }

        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        product.setDescription(description);

        boolean success = productService.updateProduct(product);

        if (success) {
            return Result.success("更新商品成功");
        } else {
            return Result.error("更新商品失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }

        deleteImage(product.getImageUrl());
        boolean success = productService.deleteProduct(id);

        if (success) {
            return Result.success("删除商品成功");
        } else {
            return Result.error("删除商品失败");
        }
    }

    @GetMapping("/list")
    public Result<Page<Product>> getProductList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {

        Page<Product> page = productService.getProductPage(current, size);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Product> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);

        if (product != null) {
            return Result.success(product);
        } else {
            return Result.error("商品不存在");
        }
    }

    private String saveImage(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + fileExtension;

        String imagePath = "/springboot2/image/" + newFileName;
        File dest = new File(new File(".").getAbsolutePath() + imagePath);

        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
            return imagePath;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void deleteImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            File file = new File(new File(".").getAbsolutePath() + imageUrl);
            if (file.exists()) {
                file.delete();
            }
        }
    }
}
