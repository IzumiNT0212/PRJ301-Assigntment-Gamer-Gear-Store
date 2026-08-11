package service;

import entity.Category;
import java.time.LocalDateTime;
import java.util.List;
import repository.CategoryRepository;

public class CategoryService {

    private final CategoryRepository categoryRepository
            = new CategoryRepository();

    public List<Category> all() {
        return categoryRepository.findAllActive();
    }

    public Category get(int categoryID) {
        return categoryRepository.find(categoryID);
    }

    public void save(Category category) {
        validate(category);

        Category duplicate
                = categoryRepository.findByNameIgnoreCase(
                        category.getCategoryName()
                );

        if (category.getCategoryID() == null) {
            if (duplicate != null) {
                if (Boolean.FALSE.equals(
                        duplicate.getIsActive()
                )) {
                    duplicate.setCategoryName(
                            category.getCategoryName()
                    );
                    duplicate.setDescription(
                            category.getDescription()
                    );
                    duplicate.setImageUrl(
                            category.getImageUrl()
                    );
                    duplicate.setIsActive(true);
                    categoryRepository.save(duplicate);
                    return;
                }

                throw new IllegalArgumentException(
                        "Category name already exists."
                );
            }

            if (category.getCreatedAt() == null) {
                category.setCreatedAt(
                        LocalDateTime.now()
                );
            }

            category.setIsActive(true);
            categoryRepository.create(category);
            return;
        }

        if (duplicate != null
                && !duplicate.getCategoryID().equals(
                        category.getCategoryID()
                )) {
            throw new IllegalArgumentException(
                    "Category name already exists."
            );
        }

        category.setIsActive(true);
        categoryRepository.save(category);
    }

    public void deactivate(int categoryID) {
        Category category
                = categoryRepository.find(categoryID);

        if (category == null
                || Boolean.FALSE.equals(
                        category.getIsActive()
                )) {
            throw new IllegalArgumentException(
                    "Category does not exist or has already been deleted."
            );
        }

        category.setIsActive(false);
        categoryRepository.save(category);
    }

    private void validate(Category category) {
        if (category == null) {
            throw new IllegalArgumentException(
                    "Category data is required."
            );
        }

        String categoryName = trim(
                category.getCategoryName()
        );

        if (categoryName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name is required."
            );
        }

        category.setCategoryName(categoryName);
        category.setDescription(
                trim(category.getDescription())
        );
        category.setImageUrl(
                trim(category.getImageUrl())
        );
    }

    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}
