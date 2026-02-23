package com.example;

import com.example.model.Product;
import com.example.service.ImporterService;
import com.example.service.ProductService;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;


//He intentado hacer ambos ejercicios aqui pero al final tengo errores de ejecucion
import java.util.List;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("examPU");

        try {
            ImporterService importer = new ImporterService();
            ProductService productService = new ProductService(emf);

            var imported = importer.readFromCSV("productossin.csv");
            productService.insertAll(imported);

            List<Product> low = productService.findLowStock(20);
            System.out.println("LOW STOCK < 20: " + low.size());

            List<Product> mid = productService.priceIn(10.0, 100.0);
            System.out.println("PRICE BETWEEN 10 AND 100: " + mid.size());
        } finally {
            emf.close();
        }
    }
}
