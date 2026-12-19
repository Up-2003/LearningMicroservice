package com.ecommerce.product.config;

import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            log.info("Seeding initial categories and products...");

            Category beauty = categoryRepository.save(Category.builder()
                    .name("Beauty & Skincare")
                    .description("Dermatologist-recommended skincare, cosmetics and makeup")
                    .iconUrl("https://images.unsplash.com/photo-1596462502278-27bfdc403348")
                    .build());

            Category electronics = categoryRepository.save(Category.builder()
                    .name("Electronics")
                    .description("Gadgets, laptops, smartphones and accessories")
                    .iconUrl("https://images.unsplash.com/photo-1519389950473-47ba0277781c")
                    .build());

            Category fashion = categoryRepository.save(Category.builder()
                    .name("Fashion")
                    .description("Clothing, shoes and fashion accessories")
                    .iconUrl("https://images.unsplash.com/photo-1445205170230-053b83016050")
                    .build());

            Category books = categoryRepository.save(Category.builder()
                    .name("Books")
                    .description("Fiction, non-fiction, academic and e-books")
                    .iconUrl("https://images.unsplash.com/photo-1512820790803-83ca734da794")
                    .build());

            Category home = categoryRepository.save(Category.builder()
                    .name("Home & Kitchen")
                    .description("Appliances, furniture and home decor")
                    .iconUrl("https://images.unsplash.com/photo-1556911220-e15b29be8c8f")
                    .build());

            productRepository.saveAll(List.of(
                    // Beauty & Skincare Products
                    Product.builder()
                            .name("CeraVe Hydrating Facial Cleanser")
                            .description("Formulated with Hyaluronic Acid & Ceramides for Dry to Normal skin. Gentle, non-stripping daily cleanser.")
                            .price(new BigDecimal("15.99"))
                            .stockQuantity(150)
                            .imageUrl("https://images.unsplash.com/photo-1556228720-195a672e8a03")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("La Roche-Posay Effaclar Purifying Foaming Gel")
                            .description("Purifying daily face wash for Oily & Acne-Prone skin. Cleanses blemishes and regulates sebum without overdrying.")
                            .price(new BigDecimal("19.99"))
                            .stockQuantity(100)
                            .imageUrl("https://images.unsplash.com/photo-1571781926291-c477ebfd024b")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("The Ordinary Niacinamide 10% + Zinc 1%")
                            .description("High-strength vitamin and mineral blemish formula. Reduces the appearance of skin blemishes and congestion for Oily & Combination skin.")
                            .price(new BigDecimal("10.50"))
                            .stockQuantity(250)
                            .imageUrl("https://images.unsplash.com/photo-1620916566398-39f1143ab7be")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("COSRX Advanced Snail 96 Mucin Power Essence")
                            .description("96% Snail Secretion Filtrate for deep repair, soothing irritation, and glass-skin hydration. Ideal for Sensitive & Dull skin.")
                            .price(new BigDecimal("18.00"))
                            .stockQuantity(120)
                            .imageUrl("https://images.unsplash.com/photo-1608248597359-07b1a8f6d892")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Neutrogena Hydro Boost Water Gel Moisturizer")
                            .description("Oil-free, non-comedogenic water-gel moisturizer with Hyaluronic Acid. Instantly quenches dry skin and absorbs quickly.")
                            .price(new BigDecimal("22.50"))
                            .stockQuantity(180)
                            .imageUrl("https://images.unsplash.com/photo-1567928815116-2c96c4217112")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Fenty Beauty Pro Filt'r Soft Matte Longwear Foundation")
                            .description("Award-winning oil-free soft matte foundation with climate-adaptive technology. Sweat and shine resistant for Oily and Combination skin.")
                            .price(new BigDecimal("40.00"))
                            .stockQuantity(80)
                            .imageUrl("https://images.unsplash.com/photo-1522337360788-8b13dee7a37e")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Rare Beauty Liquid Touch Weightless Foundation")
                            .description("Serum-like, weightless breathable foundation that melts onto skin for natural, dewy, radiant coverage. Great for Normal to Dry skin.")
                            .price(new BigDecimal("30.00"))
                            .stockQuantity(90)
                            .imageUrl("https://images.unsplash.com/photo-1512496015851-a90fb38ba796")
                            .category(beauty)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Laura Mercier Translucent Loose Setting Powder")
                            .description("Cult-favorite translucent setting powder providing 16-hour matte finish with zero flashback. Sets makeup and controls shine.")
                            .price(new BigDecimal("44.00"))
                            .stockQuantity(110)
                            .imageUrl("https://images.unsplash.com/photo-1516975080664-ed2fc6a32937")
                            .category(beauty)
                            .active(true)
                            .build(),

                    // Electronics & Others
                    Product.builder()
                            .name("Apple MacBook Air M2")
                            .description("13.6-inch Liquid Retina Display, 8GB RAM, 256GB SSD Storage, Backlit Keyboard")
                            .price(new BigDecimal("999.00"))
                            .stockQuantity(50)
                            .imageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8")
                            .category(electronics)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Sony WH-1000XM5 Wireless Headphones")
                            .description("Industry-leading noise canceling with Auto NC Optimizer, crystal clear hands-free calling")
                            .price(new BigDecimal("348.00"))
                            .stockQuantity(120)
                            .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e")
                            .category(electronics)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Classic Cotton Casual T-Shirt")
                            .description("100% Premium Combed Cotton, Breathable and comfortable everyday fit")
                            .price(new BigDecimal("19.99"))
                            .stockQuantity(200)
                            .imageUrl("https://images.unsplash.com/photo-1521572267360-ee0c2909d518")
                            .category(fashion)
                            .active(true)
                            .build(),

                    Product.builder()
                            .name("Clean Code by Robert C. Martin")
                            .description("A Handbook of Agile Software Craftsmanship, timeless guide for developers")
                            .price(new BigDecimal("42.50"))
                            .stockQuantity(85)
                            .imageUrl("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c")
                            .category(books)
                            .active(true)
                            .build()
            ));

            log.info("Sample catalog data successfully seeded!");
        }
    }
}
