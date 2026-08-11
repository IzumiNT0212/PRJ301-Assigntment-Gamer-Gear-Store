package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblShipments")
public class Shipment implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer shipmentID;
    @OneToOne @JoinColumn(name="orderID",nullable=false,unique=true) private Order order;
    private String carrier; private String trackingNumber; private String shipmentStatus="PREPARING"; private LocalDateTime shippedDate; private LocalDateTime deliveredDate; private String shippingNote;
    public Shipment(){}
    public Integer getShipmentID(){return shipmentID;} public void setShipmentID(Integer v){shipmentID=v;}
    public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
    public String getCarrier(){return carrier;} public void setCarrier(String v){carrier=v;}
    public String getTrackingNumber(){return trackingNumber;} public void setTrackingNumber(String v){trackingNumber=v;}
    public String getShipmentStatus(){return shipmentStatus;} public void setShipmentStatus(String v){shipmentStatus=v;}
    public LocalDateTime getShippedDate(){return shippedDate;} public void setShippedDate(LocalDateTime v){shippedDate=v;}
    public LocalDateTime getDeliveredDate(){return deliveredDate;} public void setDeliveredDate(LocalDateTime v){deliveredDate=v;}
    public String getShippingNote(){return shippingNote;} public void setShippingNote(String v){shippingNote=v;}
}
