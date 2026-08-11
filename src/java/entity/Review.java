package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblReviews")
public class Review implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer reviewID;
    @ManyToOne @JoinColumn(name="userID",nullable=false) private User user;
    @ManyToOne @JoinColumn(name="productID",nullable=false) private Product product;
    @ManyToOne @JoinColumn(name="orderID",nullable=false) private Order order;
    private Integer rating; private String comment; private Boolean isApproved=false; private LocalDateTime createdAt; private LocalDateTime updatedAt;
    public Review(){}
    public Integer getReviewID(){return reviewID;} public void setReviewID(Integer v){reviewID=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
    public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
    public Integer getRating(){return rating;} public void setRating(Integer v){rating=v;}
    public String getComment(){return comment;} public void setComment(String v){comment=v;}
    public Boolean getIsApproved(){return isApproved;} public void setIsApproved(Boolean v){isApproved=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}
