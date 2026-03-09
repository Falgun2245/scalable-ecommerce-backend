package com.ecommerce.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users",uniqueConstraints={

        @UniqueConstraint(columnNames = "userName"),
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "password")
})
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @NotBlank(message = "User name must be required!!!")
    @Size(min = 4,message = "User name must be contains min 4 characters!!!")
    @Column(nullable = false)
    private String userName;

    @Email(message = "Email is not in format!!!")
    @NotBlank(message = "Email must be required!!!")
    @Size(max = 50)
    @Column(nullable = false)
    private String email;

    @Size(min = 4,message = "Password must be contains min 4 characters!!!")
    @NotBlank(message = "Password mut be required!!!")
    @Column(nullable = false)
    private String password;

    @Getter
    @Setter
    @ManyToMany(cascade = {CascadeType.PERSIST,CascadeType.MERGE}
    ,fetch = FetchType.EAGER)
    @JoinTable(

            name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "user",fetch = FetchType.LAZY,cascade = {CascadeType.PERSIST,CascadeType.MERGE})
    private List<Address> address = new ArrayList<>();

    @ToString.Exclude
    @OneToMany(mappedBy = "user",cascade = {CascadeType.PERSIST,CascadeType.MERGE},
    fetch = FetchType.LAZY,orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    public Users(String username, String email, String password) {
        this.userName=username;
        this.email=email;
        this.password=password;
    }

    @JsonIgnore
    @ToString.Exclude
    @OneToOne(mappedBy = "user",fetch = FetchType.EAGER,cascade =
            {CascadeType.PERSIST,CascadeType.MERGE},orphanRemoval = true)
    private Cart cart;
}