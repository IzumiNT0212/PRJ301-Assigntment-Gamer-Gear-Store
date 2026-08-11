package service;

import entity.Brand;
import entity.Category;
import entity.Product;
import entity.ProductImage;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import repository.BrandRepository;
import repository.CategoryRepository;
import repository.ProductImageRepository;
import repository.ProductRepository;

public class ProductService {

    private final ProductRepository products = new ProductRepository();
    private final ProductImageRepository images = new ProductImageRepository();
    private final CategoryRepository categories = new CategoryRepository();
    private final BrandRepository brands = new BrandRepository();

    public List<Product> search(
            String keyword,
            Integer categoryID,
            Integer brandID,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size) {

        return products.search(
                keyword,
                categoryID,
                brandID,
                minPrice,
                maxPrice,
                page,
                size
        );
    }

    public long count(
            String keyword,
            Integer categoryID,
            Integer brandID,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        return products.count(
                keyword,
                categoryID,
                brandID,
                minPrice,
                maxPrice
        );
    }

    public Product get(int id) {
        return products.find(id);
    }

    public List<Product> all() {
        return products.findAll();
    }

    public List<Category> categories() {
        return categories.findAll();
    }

    public List<Brand> brands() {
        return brands.findAll();
    }

    public List<ProductImage> images(int productID) {
        return images.findByProduct(productID);
    }

    public void save(Product product, int categoryID, int brandID) {
        product.setCategory(categories.find(categoryID));
        product.setBrand(brands.find(brandID));

        if (product.getProductID() == null) {
            product.setCreatedAt(LocalDateTime.now());
            products.create(product);
        } else {
            product.setUpdatedAt(LocalDateTime.now());
            products.save(product);
        }
    }

    public void delete(int id) {
        products.softDelete(id);
    }

    public void saveImage(ProductImage image, int productID) {
        Product product = products.find(productID);
        if (product == null) {
            throw new IllegalArgumentException("Product does not exist.");
        }

        boolean wasMain = false;
        if (image.getImageID() != null) {
            ProductImage stored = images.find(image.getImageID());
            wasMain = stored != null
                    && Boolean.TRUE.equals(stored.getIsMain());
        }

        image.setProduct(product);

        if (image.getCreatedAt() == null) {
            image.setCreatedAt(LocalDateTime.now());
        }

        if (image.getImageID() == null) {
            images.create(image);
        } else {
            images.save(image);
        }

        if (Boolean.TRUE.equals(image.getIsMain())) {
            images.clearMainImage(productID, image.getImageID());
            product.setThumbnailUrl(image.getImageUrl());
            products.save(product);
        } else if (wasMain) {
            selectReplacementMainImage(product);
        }
    }

    public ProductImage getImage(int id) {
        return images.find(id);
    }

    public void deleteImage(int id) {
        ProductImage image = images.find(id);
        if (image == null) {
            return;
        }

        Product product = image.getProduct();
        boolean mainImage = Boolean.TRUE.equals(image.getIsMain());

        images.delete(id);

        if (mainImage && product != null) {
            selectReplacementMainImage(product);
        }
    }

    private void selectReplacementMainImage(Product product) {
        List<ProductImage> remaining = images.findByProduct(
                product.getProductID()
        );

        if (remaining.isEmpty()) {
            product.setThumbnailUrl(null);
            products.save(product);
            return;
        }

        ProductImage replacement = remaining.get(0);
        replacement.setIsMain(true);
        images.save(replacement);
        images.clearMainImage(
                product.getProductID(),
                replacement.getImageID()
        );

        product.setThumbnailUrl(replacement.getImageUrl());
        products.save(product);
    }

}
