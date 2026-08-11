package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblOrderDetails")
public class OrderDetail implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer orderDetailID;
    @ManyToOne @JoinColumn(name="orderID",nullable=false) private Order order;
    @ManyToOne @JoinColumn(name="productID",nullable=false) private Product product;
    private String productName; private Integer quantity; private BigDecimal unitPrice; private BigDecimal discountPercent; private BigDecimal lineTotal;
    public OrderDetail(){}
    public Integer getOrderDetailID(){return orderDetailID;} public void setOrderDetailID(Integer v){orderDetailID=v;}
    public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
    public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal v){unitPrice=v;}
    public BigDecimal getDiscountPercent(){return discountPercent;} public void setDiscountPercent(BigDecimal v){discountPercent=v;}
    public BigDecimal getLineTotal(){return lineTotal;} public void setLineTotal(BigDecimal v){lineTotal=v;}
}
