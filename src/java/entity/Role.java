package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import javax.persistence.*;

@Entity
@Table(name="tblRoles")
public class Role implements Serializable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer roleID;
    @Column(nullable=false, unique=true, length=50) private String roleName;
    private String description;
    private Boolean isActive=true;
    public Role(){}
    public Integer getRoleID(){return roleID;} public void setRoleID(Integer v){roleID=v;}
    public String getRoleName(){return roleName;} public void setRoleName(String v){roleName=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
}
