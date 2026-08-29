/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 *
 * @author Welcome
 */
@Entity
@Table(name = "friend_list")
public class FriendList implements Serializable {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users user_id;
    
    @ManyToOne
    @JoinColumn(name = "friend_id")
    private Users friend_id;
    
    @Enumerated(EnumType.STRING)
    @Column(name="user_status",length = 30, nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "display_name",length = 100,nullable = true)
    private String displayName;
    
    public FriendList() {
    }

    public FriendList(Users user_id, Users friend_id) {
        this.user_id = user_id;
        this.friend_id = friend_id;
    }

    public FriendList(Users user_id, Users friend_id, String displayName) {
        this.user_id = user_id;
        this.friend_id = friend_id;
        this.displayName = displayName;
    }
    

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Users getUser_id() {
        return user_id;
    }

    public void setUser_id(Users user_id) {
        this.user_id = user_id;
    }

    public Users getFriend_id() {
        return friend_id;
    }

    public void setFriend_id(Users friend_id) {
        this.friend_id = friend_id;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    
}
