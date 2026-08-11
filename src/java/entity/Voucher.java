package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblVouchers")
public class Voucher implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer voucherID;
    @Column(nullable=false,unique=true,length=50) private String code; private String description; private String discountType; private BigDecimal discountValue; private BigDecimal minOrderAmount; private BigDecimal maxDiscountAmount; private Integer quantity; private LocalDateTime startDate; private LocalDateTime endDate; private Boolean isActive=true;
    public Voucher(){}
    public Integer getVoucherID(){return voucherID;} public void setVoucherID(Integer v){voucherID=v;}
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getDiscountType(){return discountType;} public void setDiscountType(String v){discountType=v;}
    public BigDecimal getDiscountValue(){return discountValue;} public void setDiscountValue(BigDecimal v){discountValue=v;}
    public BigDecimal getMinOrderAmount(){return minOrderAmount;} public void setMinOrderAmount(BigDecimal v){minOrderAmount=v;}
    public BigDecimal getMaxDiscountAmount(){return maxDiscountAmount;} public void setMaxDiscountAmount(BigDecimal v){maxDiscountAmount=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public LocalDateTime getStartDate(){return startDate;} public void setStartDate(LocalDateTime v){startDate=v;}
    public LocalDateTime getEndDate(){return endDate;} public void setEndDate(LocalDateTime v){endDate=v;}
    public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
}
