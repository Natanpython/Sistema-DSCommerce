package com.devSuperior.DSCommerci.tests;

import com.devSuperior.DSCommerci.entities.Category;
import com.devSuperior.DSCommerci.entities.Product;

public class ProductFactory {
    public static Product createProduct() {
        Category category = CategoryFactory.createCategory();
        Product product = new Product(1L, "PlayStation 5", "PlayStation 5 é um videogame de oitava geração desenvolvido pela Sony Interactive Entertainment. O console foi lançado em novembro de 2020 e é o sucessor do PlayStation 4.", 4999.99, "https://raw.githubusercontent.com/devsuperior/dscatalog-resources/master/backend/img/1-big.jpg");
        product.getCategories().add(category);
        return product;
    }

    public static Product createProduct( String name) {
        Product product = createProduct();
        product.setName(name);
        return product;
    }
}
