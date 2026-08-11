package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblAddresses")
public class Address implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer addressID;
    @ManyToOne @JoinColumn(name="userID",nullable=false) private User user;
    private String receiverName; private String receiverPhone; private String province; private String district; private String ward; private String detailAddress; private Boolean isDefault=false; private LocalDateTime createdAt;
    public Address(){}
    public Integer getAddressID(){return addressID;} public void setAddressID(Integer v){addressID=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public String getReceiverName(){return receiverName;} public void setReceiverName(String v){receiverName=v;}
    public String getReceiverPhone(){return receiverPhone;} public void setReceiverPhone(String v){receiverPhone=v;}
    public String getProvince(){return province;} public void setProvince(String v){province=v;}
    public String getDistrict(){return district;} public void setDistrict(String v){district=v;}
    public String getWard(){return ward;} public void setWard(String v){ward=v;}
    public String getDetailAddress(){return detailAddress;} public void setDetailAddress(String v){detailAddress=v;}
    public Boolean getIsDefault(){return isDefault;} public void setIsDefault(Boolean v){isDefault=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
