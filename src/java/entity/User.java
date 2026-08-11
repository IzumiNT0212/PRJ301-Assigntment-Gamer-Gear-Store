package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblUsers")
public class User implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer userID;
    @ManyToOne @JoinColumn(name="roleID", nullable=false) private Role role;
    @Column(nullable=false,unique=true,length=50) private String username;
    @Column(nullable=false,unique=true,length=150) private String email;
    @Column(nullable=false,length=255) private String passwordHash;
    @Column(nullable=false,length=150) private String fullName;
    private String phone; private String avatarUrl; private Boolean isEmailVerified=false;
    private String resetToken; private LocalDateTime resetTokenExpiry; private String verificationToken; private LocalDateTime verificationTokenExpiry;
    private String status="ACTIVE"; private LocalDateTime createdAt; private LocalDateTime updatedAt;
    public User(){}
    public Integer getUserID(){return userID;} public void setUserID(Integer v){userID=v;}
    public Role getRole(){return role;} public void setRole(Role v){role=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getAvatarUrl(){return avatarUrl;} public void setAvatarUrl(String v){avatarUrl=v;}
    public Boolean getIsEmailVerified(){return isEmailVerified;} public void setIsEmailVerified(Boolean v){isEmailVerified=v;}
    public String getResetToken(){return resetToken;} public void setResetToken(String v){resetToken=v;}
    public LocalDateTime getResetTokenExpiry(){return resetTokenExpiry;} public void setResetTokenExpiry(LocalDateTime v){resetTokenExpiry=v;}
    public String getVerificationToken(){return verificationToken;} public void setVerificationToken(String v){verificationToken=v;}
    public LocalDateTime getVerificationTokenExpiry(){return verificationTokenExpiry;} public void setVerificationTokenExpiry(LocalDateTime v){verificationTokenExpiry=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}
