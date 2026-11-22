package com.Grenche.BirdsFactory.Module;

import com.Grenche.BirdsFactory.Module.Enum.Role;
import com.Grenche.BirdsFactory.Module.Enum.Status;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.Set;


@Entity
@Data
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "userid")
    private Long userID;

    @Column(name = "username")
    private String userName;

    @Column(unique = true, nullable = false)
    private String userEmail;

    @Column(name = "userphone")
    private String userPhone;

    @ElementCollection(targetClass = Role.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_user_role", joinColumns = @JoinColumn(name = "user_userid"))
    @Column(name = "userrole")
    private Set<Role> userRole;

    @ElementCollection(targetClass = Status.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_user_status", joinColumns = @JoinColumn(name = "user_userid"))
    @Column(name = "userstatus")
    private Set<Status> userStatus;

    @Column(nullable = false)
    private String password;


    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

}
