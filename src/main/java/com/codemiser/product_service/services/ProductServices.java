package com.codemiser.product_service.services;

import com.codemiser.product_service.dto.UpdateProductCountReq;
import com.codemiser.product_service.modals.Product;
import com.codemiser.product_service.repositories.ProductRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServices {
    @Autowired
    ProductRepo repo;

    public Product addProduct(Product product, MultipartFile image) throws IOException {
        product.setImage(image.getBytes());
        product.setImageType(image.getContentType());
        return repo.save(product);
    }

    public List<Product> getProducts() {
        return repo.findAll();
    }

    public List<Product> getProductsByIds(List<Integer> productsIds) {
        return repo.findAllById(productsIds);
    }

    public List<Product> updateProductStock(List<UpdateProductCountReq> updateProductData) {
        List<Integer> ids = updateProductData.stream().map(UpdateProductCountReq::productId).toList();
        List<Product> products = repo.findAllById(ids);
        for(Product p : products){
            UpdateProductCountReq product = updateProductData.stream().filter(updateProduct->updateProduct.productId().equals(p.getProductId())).findFirst().orElse(null);
            if(p.getStockAvailable()> 0 && p.getStockAvailable() >= product.count()) {
                p.setStockAvailable(p.getStockAvailable() - product.count());
            } else{
                throw new RuntimeException("The reserve stock count for the product is highr the current stock reserve");
            }
        }
        return repo.saveAll(products);
    }

    @Transactional
    public void fallbackUpdateProductStock(@RequestBody List<UpdateProductCountReq> updateProductData){
        List<Integer> ids = updateProductData.stream().map(UpdateProductCountReq::productId).toList();
        List<Product> products = repo.findAllById(ids);
        for(Product p : products){
            UpdateProductCountReq product = updateProductData.stream().filter(updateProduct->updateProduct.productId().equals(p.getProductId())).findFirst().orElse(null);
                p.setStockAvailable(p.getStockAvailable() + product.count());
        }
        repo.saveAll(products);
    }
}
