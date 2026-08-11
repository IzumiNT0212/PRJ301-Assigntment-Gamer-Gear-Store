package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblBrands")
public class Brand implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer brandID;
    @Column(nullable=false,unique=true,length=100) private String brandName;
    private String description; private String logoUrl; private Boolean isActive=true; private LocalDateTime createdAt;
    public Brand(){}
    public Integer getBrandID(){return brandID;} public void setBrandID(Integer v){brandID=v;}
    public String getBrandName(){return brandName;} public void setBrandName(String v){brandName=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getLogoUrl(){return logoUrl;} public void setLogoUrl(String v){logoUrl=v;}
    public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
