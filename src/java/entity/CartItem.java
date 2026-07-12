package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblCartItems")
public class CartItem implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer cartItemID;
    @ManyToOne @JoinColumn(name="cartID",nullable=false) private Cart cart;
    @ManyToOne @JoinColumn(name="productID",nullable=false) private Product product;
    private Integer quantity; private BigDecimal unitPrice; private LocalDateTime createdAt; private LocalDateTime updatedAt;
    public CartItem(){}
    @Transient public BigDecimal getLineTotal(){return unitPrice==null||quantity==null?BigDecimal.ZERO:unitPrice.multiply(BigDecimal.valueOf(quantity));}
    public Integer getCartItemID(){return cartItemID;} public void setCartItemID(Integer v){cartItemID=v;}
    public Cart getCart(){return cart;} public void setCart(Cart v){cart=v;}
    public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal v){unitPrice=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}
