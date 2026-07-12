package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblCarts")
public class Cart implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer cartID;
    @OneToOne @JoinColumn(name="userID",nullable=false,unique=true) private User user;
    private LocalDateTime createdAt; private LocalDateTime updatedAt;
    @OneToMany(mappedBy="cart") private List<CartItem> items;
    public Cart(){}
    public Integer getCartID(){return cartID;} public void setCartID(Integer v){cartID=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
    public List<CartItem> getItems(){return items;} public void setItems(List<CartItem> v){items=v;}
}
