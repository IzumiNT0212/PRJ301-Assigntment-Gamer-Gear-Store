package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblWishlist")
public class Wishlist implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer wishlistID;
    @ManyToOne @JoinColumn(name="userID",nullable=false) private User user;
    @ManyToOne @JoinColumn(name="productID",nullable=false) private Product product;
    private LocalDateTime createdAt;
    public Wishlist(){}
    public Integer getWishlistID(){return wishlistID;} public void setWishlistID(Integer v){wishlistID=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
