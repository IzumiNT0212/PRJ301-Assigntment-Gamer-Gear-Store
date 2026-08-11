package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblOrders")
public class Order implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer orderID;
    @Column(nullable=false,unique=true,length=30) private String orderNumber;
    @ManyToOne @JoinColumn(name="userID",nullable=false) private User user;
    @ManyToOne @JoinColumn(name="addressID") private Address address;
    @ManyToOne @JoinColumn(name="voucherID") private Voucher voucher;
    private String orderStatus="PENDING"; private BigDecimal subtotal=BigDecimal.ZERO; private BigDecimal discountAmount=BigDecimal.ZERO; private BigDecimal shippingFee=BigDecimal.ZERO; private BigDecimal totalAmount=BigDecimal.ZERO; private String customerNote; private LocalDateTime createdAt; private LocalDateTime updatedAt;
    @OneToMany(mappedBy="order") private List<OrderDetail> details;
    public Order(){}
    public Integer getOrderID(){return orderID;} public void setOrderID(Integer v){orderID=v;}
    public String getOrderNumber(){return orderNumber;} public void setOrderNumber(String v){orderNumber=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public Address getAddress(){return address;} public void setAddress(Address v){address=v;}
    public Voucher getVoucher(){return voucher;} public void setVoucher(Voucher v){voucher=v;}
    public String getOrderStatus(){return orderStatus;} public void setOrderStatus(String v){orderStatus=v;}
    public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
    public BigDecimal getDiscountAmount(){return discountAmount;} public void setDiscountAmount(BigDecimal v){discountAmount=v;}
    public BigDecimal getShippingFee(){return shippingFee;} public void setShippingFee(BigDecimal v){shippingFee=v;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
    public String getCustomerNote(){return customerNote;} public void setCustomerNote(String v){customerNote=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
    public List<OrderDetail> getDetails(){return details;} public void setDetails(List<OrderDetail> v){details=v;}
}
