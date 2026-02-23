package com.example.service;


import java.io.BufferedReader;
import java.io.FileReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.example.model.Product;

public class ImporterService {

    //para transportar el nombre de categoría sin bd
    public record ImportedProduct(Product product, String categoryName) {}
    //String filename = "productos.csv"
    public List<ImportedProduct> readFromCSV(String filename) { //No funciona
        List<ImportedProduct> out = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean first = true;

            while ((line = br.readLine()) != null) {
                if (first) { // cabecera
                    first = false;
                    continue;
                }
                if (line.isBlank()) continue;

                String[] parts = line.split(";");
                if (parts.length != 4) {
                    throw new IllegalArgumentException("Línea CSV inválida: " + line);
                }

                String name = parts[0].trim();
                BigDecimal price = new BigDecimal(parts[1].trim());
                Integer stock = Integer.valueOf(parts[2].trim());
                String categoryName = parts[3].trim();

                Product p = new Product();
                p.setName(name);
                p.setPrice(price);
                p.setStock(stock);
                //p.setCategory(null);
                //resuleto en ProductService

                out.add(new ImportedProduct(p, categoryName));
            }
        } catch (Exception e) {
            throw new RuntimeException("Error leyendo CSV: " + filename, e);
        }

        return out;
    }
}
