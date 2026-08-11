package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblCategories")
public class Category implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer categoryID;
    @Column(nullable=false,unique=true,length=100) private String categoryName;
    private String description; private String imageUrl; private Boolean isActive=true; private LocalDateTime createdAt;
    public Category(){}
    public Integer getCategoryID(){return categoryID;} public void setCategoryID(Integer v){categoryID=v;}
    public String getCategoryName(){return categoryName;} public void setCategoryName(String v){categoryName=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
    public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
