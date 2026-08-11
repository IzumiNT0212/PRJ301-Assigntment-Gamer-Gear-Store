package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblPayments")
public class Payment implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer paymentID;
    @OneToOne @JoinColumn(name="orderID",nullable=false,unique=true) private Order order;
    private String paymentMethod; private String paymentStatus="PENDING"; private BigDecimal amount; private String transactionCode; private String bankCode; private LocalDateTime paymentDate; private LocalDateTime createdAt;
    public Payment(){}
    public Integer getPaymentID(){return paymentID;} public void setPaymentID(Integer v){paymentID=v;}
    public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
    public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;}
    public String getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(String v){paymentStatus=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public String getTransactionCode(){return transactionCode;} public void setTransactionCode(String v){transactionCode=v;}
    public String getBankCode(){return bankCode;} public void setBankCode(String v){bankCode=v;}
    public LocalDateTime getPaymentDate(){return paymentDate;} public void setPaymentDate(LocalDateTime v){paymentDate=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
