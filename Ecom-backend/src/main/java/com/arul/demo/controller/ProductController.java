package com.arul.demo.controller;

import com.arul.demo.model.Product;
import com.arul.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@CrossOrigin("*")

@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService service;

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts(){
        return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
        //return ResponseEntity.ok(service.getAllProducts());
    }


    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable int id){
        Product product= service.getProductById(id);

        if(product!=null)
            return new ResponseEntity<>(product,HttpStatus.OK);
        else
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }



    @PostMapping("/products")
    public ResponseEntity<?> addProduct(@RequestPart Product product,
                                        @RequestParam("imagefile") MultipartFile imagefile){
        try{
            Product product1=service.addProduct(product,imagefile);
            return new ResponseEntity<>(product1,HttpStatus.CREATED);
        }
        catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @GetMapping("/products/{productId}/image")
//    public ResponseEntity<byte[]> getImageBYProductId(@PathVariable int productId){
//
//        Product product1=service.getProductById(productId);
//        byte[] imageFile= product1.getImageData();
//
//        return ResponseEntity.ok()
//                .contentType(MediaType.valueOf(product1.getImageType()))
//                .body(imageFile);
////        System.out.println(Arrays.toString(imageFile));
////        return ResponseEntity.ok(null);
//    }

    @GetMapping("/products/{productId}/image")
    public ResponseEntity<byte[]> getImageBYProductId(@PathVariable int productId) {
        Product product = service.getProductById(productId);

        if (product == null || product.getImageData() == null) {
            return ResponseEntity.notFound().build();
        }

        String mimeType = product.getImageType();
        if (mimeType == null || mimeType.isBlank()) {
            // Fallback to generic binary stream if unknown
            mimeType = "application/octet-stream";
        }

        MediaType mediaType;
        try {
            mediaType = MediaType.valueOf(mimeType);
        } catch (InvalidMediaTypeException e) {
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(product.getImageData());
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable int id,
                                                @RequestPart("products") Product product,
                                                @RequestPart(value = "imagefile", required = false) MultipartFile imagefile){

        Product product1= null;
        try {
            product1 = service.updateProduct(id,product,imagefile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if(product1!=null){
            return new ResponseEntity<>("Updated",HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("Failed to update",HttpStatus.BAD_REQUEST);
        }

    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id){
        Product prod=service.getProductById(id);
        if(prod!=null){
            service.deleteProduct(id);
            return new ResponseEntity<>("Deleted",HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("product not found ",HttpStatus.NOT_FOUND);
        }
    }

//    private Object keyword;
    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword){
        List<Product> products=service.searchProducts(keyword);
        return new ResponseEntity<>(products,HttpStatus.OK);
    }




}
