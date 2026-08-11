package service;

import entity.Brand;
import java.time.LocalDateTime;
import java.util.List;
import repository.BrandRepository;

public class BrandService {

    private final BrandRepository brandRepository
            = new BrandRepository();

    public List<Brand> all() {
        return brandRepository.findAllActive();
    }

    public Brand get(int brandID) {
        return brandRepository.find(brandID);
    }

    public void save(Brand brand) {
        validate(brand);

        Brand duplicate
                = brandRepository.findByNameIgnoreCase(
                        brand.getBrandName()
                );

        if (brand.getBrandID() == null) {
            if (duplicate != null) {
                if (Boolean.FALSE.equals(
                        duplicate.getIsActive()
                )) {
                    duplicate.setBrandName(
                            brand.getBrandName()
                    );
                    duplicate.setDescription(
                            brand.getDescription()
                    );
                    duplicate.setLogoUrl(
                            brand.getLogoUrl()
                    );
                    duplicate.setIsActive(true);
                    brandRepository.save(duplicate);
                    return;
                }

                throw new IllegalArgumentException(
                        "Brand name already exists."
                );
            }

            if (brand.getCreatedAt() == null) {
                brand.setCreatedAt(
                        LocalDateTime.now()
                );
            }

            brand.setIsActive(true);
            brandRepository.create(brand);
            return;
        }

        if (duplicate != null
                && !duplicate.getBrandID().equals(
                        brand.getBrandID()
                )) {
            throw new IllegalArgumentException(
                    "Brand name already exists."
            );
        }

        brand.setIsActive(true);
        brandRepository.save(brand);
    }

    public void deactivate(int brandID) {
        Brand brand = brandRepository.find(brandID);

        if (brand == null
                || Boolean.FALSE.equals(
                        brand.getIsActive()
                )) {
            throw new IllegalArgumentException(
                    "Brand does not exist or has already been deleted."
            );
        }

        brand.setIsActive(false);
        brandRepository.save(brand);
    }

    private void validate(Brand brand) {
        if (brand == null) {
            throw new IllegalArgumentException(
                    "Brand data is required."
            );
        }

        String brandName = trim(
                brand.getBrandName()
        );

        if (brandName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Brand name is required."
            );
        }

        brand.setBrandName(brandName);
        brand.setDescription(
                trim(brand.getDescription())
        );
        brand.setLogoUrl(
                trim(brand.getLogoUrl())
        );
    }

    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}
