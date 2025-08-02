package com.inventory.productservice.config;

import com.inventory.productservice.entity.Category;
import com.inventory.productservice.entity.Product;
import com.inventory.productservice.entity.ProductStatus;
import com.inventory.productservice.entity.Supplier;
import com.inventory.productservice.entity.SupplierStatus;
import com.inventory.productservice.repository.CategoryRepository;
import com.inventory.productservice.repository.ProductRepository;
import com.inventory.productservice.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only load data if no categories exist
        if (categoryRepository.count() == 0) {
            loadCategories();
        }
        
        // Only load data if no suppliers exist
        if (supplierRepository.count() == 0) {
            loadSuppliers();
        }
        
        // Only load data if no products exist
        if (productRepository.count() == 0) {
            loadProducts();
        }
    }

    private void loadCategories() {
        // Root categories
        Category electronics = Category.builder()
                .name("Electronics")
                .description("Electronic devices and accessories")
                .sortOrder(1)
                .build();

        Category clothing = Category.builder()
                .name("Clothing")
                .description("Apparel and fashion items")
                .sortOrder(2)
                .build();

        Category books = Category.builder()
                .name("Books")
                .description("Books and publications")
                .sortOrder(3)
                .build();

        Category home = Category.builder()
                .name("Home & Garden")
                .description("Home improvement and garden supplies")
                .sortOrder(4)
                .build();

        // Save root categories
        List<Category> rootCategories = Arrays.asList(electronics, clothing, books, home);
        categoryRepository.saveAll(rootCategories);

        // Sub-categories for Electronics
        Category smartphones = Category.builder()
                .name("Smartphones")
                .description("Mobile phones and accessories")
                .parentCategory(electronics)
                .sortOrder(1)
                .build();

        Category laptops = Category.builder()
                .name("Laptops")
                .description("Portable computers")
                .parentCategory(electronics)
                .sortOrder(2)
                .build();

        Category accessories = Category.builder()
                .name("Accessories")
                .description("Electronic accessories")
                .parentCategory(electronics)
                .sortOrder(3)
                .build();

        // Sub-categories for Clothing
        Category mensClothing = Category.builder()
                .name("Men's Clothing")
                .description("Clothing for men")
                .parentCategory(clothing)
                .sortOrder(1)
                .build();

        Category womensClothing = Category.builder()
                .name("Women's Clothing")
                .description("Clothing for women")
                .parentCategory(clothing)
                .sortOrder(2)
                .build();

        Category kidsClothing = Category.builder()
                .name("Kids' Clothing")
                .description("Clothing for children")
                .parentCategory(clothing)
                .sortOrder(3)
                .build();

        // Save sub-categories
        List<Category> subCategories = Arrays.asList(
                smartphones, laptops, accessories,
                mensClothing, womensClothing, kidsClothing
        );
        categoryRepository.saveAll(subCategories);

        System.out.println("✅ Product Service: Loaded " + (rootCategories.size() + subCategories.size()) + " categories");
    }

    private void loadSuppliers() {
        List<Supplier> suppliers = Arrays.asList(
            // Electronics suppliers
            Supplier.builder()
                .name("TechCorp Electronics")
                .description("Leading electronics supplier")
                .contactPerson("John Smith")
                .email("john.smith@techcorp.com")
                .phone("+1-555-0101")
                .address("123 Tech Street")
                .city("San Francisco")
                .state("CA")
                .postalCode("94105")
                .country("USA")
                .website("https://techcorp.com")
                .taxId("TAX123456")
                .paymentTerms("Net 30")
                .creditLimit(100000.0)
                .status(SupplierStatus.ACTIVE)
                .rating(5)
                .build(),

            Supplier.builder()
                .name("Global Gadgets Ltd")
                .description("International gadget supplier")
                .contactPerson("Sarah Johnson")
                .email("sarah.johnson@globalgadgets.com")
                .phone("+1-555-0202")
                .address("456 Innovation Ave")
                .city("Seattle")
                .state("WA")
                .postalCode("98101")
                .country("USA")
                .website("https://globalgadgets.com")
                .taxId("TAX789012")
                .paymentTerms("Net 45")
                .creditLimit(75000.0)
                .status(SupplierStatus.ACTIVE)
                .rating(4)
                .build(),

            // Clothing suppliers
            Supplier.builder()
                .name("Fashion Forward Inc")
                .description("Trendy fashion supplier")
                .contactPerson("Mike Davis")
                .email("mike.davis@fashionforward.com")
                .phone("+1-555-0303")
                .address("789 Fashion Blvd")
                .city("New York")
                .state("NY")
                .postalCode("10001")
                .country("USA")
                .website("https://fashionforward.com")
                .taxId("TAX345678")
                .paymentTerms("Net 30")
                .creditLimit(50000.0)
                .status(SupplierStatus.ACTIVE)
                .rating(4)
                .build(),

            Supplier.builder()
                .name("Classic Apparel Co")
                .description("Traditional clothing supplier")
                .contactPerson("Lisa Wilson")
                .email("lisa.wilson@classicapparel.com")
                .phone("+1-555-0404")
                .address("321 Classic Lane")
                .city("Chicago")
                .state("IL")
                .postalCode("60601")
                .country("USA")
                .website("https://classicapparel.com")
                .taxId("TAX901234")
                .paymentTerms("Net 60")
                .creditLimit(60000.0)
                .status(SupplierStatus.ACTIVE)
                .rating(3)
                .build(),

            // Book suppliers
            Supplier.builder()
                .name("BookWorld Publishers")
                .description("Educational and fiction books")
                .contactPerson("David Brown")
                .email("david.brown@bookworld.com")
                .phone("+1-555-0505")
                .address("654 Book Street")
                .city("Boston")
                .state("MA")
                .postalCode("02101")
                .country("USA")
                .website("https://bookworld.com")
                .taxId("TAX567890")
                .paymentTerms("Net 30")
                .creditLimit(40000.0)
                .status(SupplierStatus.ACTIVE)
                .rating(5)
                .build(),

            // Home & Garden suppliers
            Supplier.builder()
                .name("Home Essentials Plus")
                .description("Home improvement supplies")
                .contactPerson("Emma Taylor")
                .email("emma.taylor@homeessentials.com")
                .phone("+1-555-0606")
                .address("987 Home Drive")
                .city("Dallas")
                .state("TX")
                .postalCode("75201")
                .country("USA")
                .website("https://homeessentials.com")
                .taxId("TAX234567")
                .paymentTerms("Net 30")
                .creditLimit(80000.0)
                .status(SupplierStatus.ACTIVE)
                .rating(4)
                .build()
        );

        supplierRepository.saveAll(suppliers);
        System.out.println("✅ Product Service: Loaded " + suppliers.size() + " suppliers");
    }

    private void loadProducts() {
        // Get categories and suppliers for relationships
        Category smartphones = categoryRepository.findByName("Smartphones").orElse(null);
        Category laptops = categoryRepository.findByName("Laptops").orElse(null);
        Category accessories = categoryRepository.findByName("Accessories").orElse(null);
        Category mensClothing = categoryRepository.findByName("Men's Clothing").orElse(null);
        Category womensClothing = categoryRepository.findByName("Women's Clothing").orElse(null);
        Category books = categoryRepository.findByName("Books").orElse(null);
        Category home = categoryRepository.findByName("Home & Garden").orElse(null);

        Supplier techCorp = supplierRepository.findByName("TechCorp Electronics").orElse(null);
        Supplier globalGadgets = supplierRepository.findByName("Global Gadgets Ltd").orElse(null);
        Supplier fashionForward = supplierRepository.findByName("Fashion Forward Inc").orElse(null);
        Supplier classicApparel = supplierRepository.findByName("Classic Apparel Co").orElse(null);
        Supplier bookWorld = supplierRepository.findByName("BookWorld Publishers").orElse(null);
        Supplier homeEssentials = supplierRepository.findByName("Home Essentials Plus").orElse(null);

        List<Product> products = Arrays.asList(
            // Smartphones
            Product.builder()
                .name("iPhone 15 Pro")
                .description("Latest iPhone with advanced features")
                .sku("IPHONE-15-PRO")
                .barcode("1234567890123")
                .category(smartphones)
                .supplier(techCorp)
                .price(new BigDecimal("999.99"))
                .costPrice(new BigDecimal("750.00"))
                .weightKg(new BigDecimal("0.187"))
                .dimensionsCm("14.7 x 7.1 x 0.8")
                .status(ProductStatus.ACTIVE)
                .isFeatured(true)
                .imageUrl("https://example.com/iphone15pro.jpg")
                .tags("smartphone, apple, ios, 5g")
                .build(),

            Product.builder()
                .name("Samsung Galaxy S24")
                .description("Premium Android smartphone")
                .sku("SAMSUNG-S24")
                .barcode("1234567890124")
                .category(smartphones)
                .supplier(globalGadgets)
                .price(new BigDecimal("899.99"))
                .costPrice(new BigDecimal("650.00"))
                .weightKg(new BigDecimal("0.168"))
                .dimensionsCm("14.7 x 7.0 x 0.7")
                .status(ProductStatus.ACTIVE)
                .isFeatured(true)
                .imageUrl("https://example.com/samsung-s24.jpg")
                .tags("smartphone, samsung, android, 5g")
                .build(),

            // Laptops
            Product.builder()
                .name("MacBook Pro 16-inch")
                .description("Professional laptop for power users")
                .sku("MACBOOK-PRO-16")
                .barcode("1234567890125")
                .category(laptops)
                .supplier(techCorp)
                .price(new BigDecimal("2499.99"))
                .costPrice(new BigDecimal("1800.00"))
                .weightKg(new BigDecimal("2.1"))
                .dimensionsCm("35.6 x 24.8 x 1.6")
                .status(ProductStatus.ACTIVE)
                .isFeatured(true)
                .imageUrl("https://example.com/macbook-pro-16.jpg")
                .tags("laptop, apple, macos, professional")
                .build(),

            Product.builder()
                .name("Dell XPS 15")
                .description("Premium Windows laptop")
                .sku("DELL-XPS-15")
                .barcode("1234567890126")
                .category(laptops)
                .supplier(globalGadgets)
                .price(new BigDecimal("1899.99"))
                .costPrice(new BigDecimal("1400.00"))
                .weightKg(new BigDecimal("1.8"))
                .dimensionsCm("35.7 x 23.5 x 1.8")
                .status(ProductStatus.ACTIVE)
                .isFeatured(false)
                .imageUrl("https://example.com/dell-xps-15.jpg")
                .tags("laptop, dell, windows, premium")
                .build(),

            // Accessories
            Product.builder()
                .name("AirPods Pro")
                .description("Wireless earbuds with noise cancellation")
                .sku("AIRPODS-PRO")
                .barcode("1234567890127")
                .category(accessories)
                .supplier(techCorp)
                .price(new BigDecimal("249.99"))
                .costPrice(new BigDecimal("150.00"))
                .weightKg(new BigDecimal("0.045"))
                .dimensionsCm("3.0 x 2.0 x 1.0")
                .status(ProductStatus.ACTIVE)
                .isFeatured(false)
                .imageUrl("https://example.com/airpods-pro.jpg")
                .tags("earbuds, wireless, apple, noise-cancellation")
                .build(),

            // Clothing
            Product.builder()
                .name("Men's Classic T-Shirt")
                .description("Comfortable cotton t-shirt")
                .sku("MENS-TSHIRT-CLASSIC")
                .barcode("1234567890128")
                .category(mensClothing)
                .supplier(fashionForward)
                .price(new BigDecimal("24.99"))
                .costPrice(new BigDecimal("12.00"))
                .weightKg(new BigDecimal("0.2"))
                .dimensionsCm("30 x 20 x 2")
                .status(ProductStatus.ACTIVE)
                .isFeatured(false)
                .imageUrl("https://example.com/mens-tshirt.jpg")
                .tags("t-shirt, men, cotton, casual")
                .build(),

            Product.builder()
                .name("Women's Summer Dress")
                .description("Elegant summer dress")
                .sku("WOMENS-DRESS-SUMMER")
                .barcode("1234567890129")
                .category(womensClothing)
                .supplier(classicApparel)
                .price(new BigDecimal("89.99"))
                .costPrice(new BigDecimal("45.00"))
                .weightKg(new BigDecimal("0.3"))
                .dimensionsCm("35 x 25 x 3")
                .status(ProductStatus.ACTIVE)
                .isFeatured(true)
                .imageUrl("https://example.com/womens-dress.jpg")
                .tags("dress, women, summer, elegant")
                .build(),

            // Books
            Product.builder()
                .name("The Art of Programming")
                .description("Comprehensive guide to software development")
                .sku("BOOK-ART-PROGRAMMING")
                .barcode("1234567890130")
                .category(books)
                .supplier(bookWorld)
                .price(new BigDecimal("49.99"))
                .costPrice(new BigDecimal("25.00"))
                .weightKg(new BigDecimal("0.8"))
                .dimensionsCm("23 x 15 x 3")
                .status(ProductStatus.ACTIVE)
                .isFeatured(false)
                .imageUrl("https://example.com/programming-book.jpg")
                .tags("book, programming, software, development")
                .build(),

            // Home & Garden
            Product.builder()
                .name("Garden Tool Set")
                .description("Complete set of essential garden tools")
                .sku("GARDEN-TOOL-SET")
                .barcode("1234567890131")
                .category(home)
                .supplier(homeEssentials)
                .price(new BigDecimal("79.99"))
                .costPrice(new BigDecimal("40.00"))
                .weightKg(new BigDecimal("2.5"))
                .dimensionsCm("40 x 30 x 10")
                .status(ProductStatus.ACTIVE)
                .isFeatured(false)
                .imageUrl("https://example.com/garden-tools.jpg")
                .tags("garden, tools, outdoor, maintenance")
                .build(),

            // Discontinued product
            Product.builder()
                .name("Old Model Smartphone")
                .description("Previous generation smartphone")
                .sku("OLD-SMARTPHONE")
                .barcode("1234567890132")
                .category(smartphones)
                .supplier(techCorp)
                .price(new BigDecimal("299.99"))
                .costPrice(new BigDecimal("200.00"))
                .weightKg(new BigDecimal("0.150"))
                .dimensionsCm("14.0 x 7.0 x 0.8")
                .status(ProductStatus.DISCONTINUED)
                .isFeatured(false)
                .imageUrl("https://example.com/old-smartphone.jpg")
                .tags("smartphone, old, discontinued")
                .build()
        );

        productRepository.saveAll(products);
        System.out.println("✅ Product Service: Loaded " + products.size() + " products");
    }
} 