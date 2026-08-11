package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblProductImages")
public class ProductImage implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer imageID;
    @ManyToOne @JoinColumn(name="productID",nullable=false) private Product product;
    @Column(nullable=false) private String imageUrl; private String altText; private Boolean isMain=false; private Integer sortOrder=1; private LocalDateTime createdAt;
    public ProductImage(){}
    public Integer getImageID(){return imageID;} public void setImageID(Integer v){imageID=v;}
    public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
    public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
    public String getAltText(){return altText;} public void setAltText(String v){altText=v;}
    public Boolean getIsMain(){return isMain;} public void setIsMain(Boolean v){isMain=v;}
    public Integer getSortOrder(){return sortOrder;} public void setSortOrder(Integer v){sortOrder=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
