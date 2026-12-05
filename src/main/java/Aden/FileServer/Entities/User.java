package Aden.FileServer.Entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "metaData_id")
    private UserMetaData userInfo;



    public User() {}

    public Long getId() {
        return id;
    } 

    public void setId(Long id) {
        this.id = id;
    }

    public UserMetaData getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserMetaData userInfo) {
        this.userInfo = userInfo;
    }

}
