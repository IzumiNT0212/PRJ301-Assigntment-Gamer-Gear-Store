package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblProducts")
public class Product implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer productID;
    @ManyToOne @JoinColumn(name="categoryID",nullable=false) private Category category;
    @ManyToOne @JoinColumn(name="brandID",nullable=false) private Brand brand;
    @Column(nullable=false,length=200) private String productName; @Column(columnDefinition="NVARCHAR(MAX)") private String description;
    @Column(nullable=false) private BigDecimal price; private BigDecimal discountPercent=BigDecimal.ZERO; private Integer stockQuantity=0;
    @Column(nullable=false,unique=true,length=50) private String sku; private Integer warrantyMonths=12; private String thumbnailUrl;
    private Boolean isFeatured=false; private Boolean isActive=true; private LocalDateTime createdAt; private LocalDateTime updatedAt;
    @OneToMany(mappedBy="product") private List<ProductImage> images;
    public Product(){}
    @Transient public BigDecimal getFinalPrice(){ if(price==null)return BigDecimal.ZERO; BigDecimal d=discountPercent==null?BigDecimal.ZERO:discountPercent; return price.subtract(price.multiply(d).divide(BigDecimal.valueOf(100))); }
    public Integer getProductID(){return productID;} public void setProductID(Integer v){productID=v;}
    public Category getCategory(){return category;} public void setCategory(Category v){category=v;}
    public Brand getBrand(){return brand;} public void setBrand(Brand v){brand=v;}
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
    public BigDecimal getDiscountPercent(){return discountPercent;} public void setDiscountPercent(BigDecimal v){discountPercent=v;}
    public Integer getStockQuantity(){return stockQuantity;} public void setStockQuantity(Integer v){stockQuantity=v;}
    public String getSku(){return sku;} public void setSku(String v){sku=v;}
    public Integer getWarrantyMonths(){return warrantyMonths;} public void setWarrantyMonths(Integer v){warrantyMonths=v;}
    public String getThumbnailUrl(){return thumbnailUrl;} public void setThumbnailUrl(String v){thumbnailUrl=v;}
    public Boolean getIsFeatured(){return isFeatured;} public void setIsFeatured(Boolean v){isFeatured=v;}
    public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
    public List<ProductImage> getImages(){return images;} public void setImages(List<ProductImage> v){images=v;}
}
