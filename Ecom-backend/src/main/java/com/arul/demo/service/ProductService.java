package com.arul.demo.service;

import com.arul.demo.model.Product;
import com.arul.demo.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepo repo;

    public List<Product> getAllProducts() {
        return repo.findAll();
    }


    public Product getProductById(int id) {
       return repo.findById(id).orElse(null);
    }


    public Product addProduct(Product product, MultipartFile imagefile){
        product.setImageName(imagefile.getOriginalFilename());
        product.setImageType(imagefile.getContentType());
        try {
            product.setImageData(imagefile.getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return repo.save(product);
    }


    public Product updateProduct(int id, Product product, MultipartFile imagefile) throws IOException {
        product.setImageData(imagefile.getBytes());
        product.setImageName(imagefile.getOriginalFilename());
        product.setImageType(imagefile.getContentType());
       return repo.save(product);
    }

    public void deleteProduct(int id) {
        repo.deleteById(id);
    }

    public List<Product> searchProducts(String keyword) {
        return repo.searchProduct(keyword);
    }
}
