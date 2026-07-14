package com.requestmanagement.system.entity;

import com.requestmanagement.system.entity.enums.RoleName;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @NotBlank
    @Size(min = 2 ,max = 50,message = "isim 2 ile 50 karakter arasında olmalıdır")
    @Column(name = "first_name",nullable = false,length = 50)
    private String firstName;

    @NotBlank
    @Size(min = 2,max = 50,message = "soyisim 2 ile 50 karakter arasında olmalıdır")
    @Column(name = "last_name",nullable = false,length = 50)
    private String lastName;

    @NotBlank
    @Column(nullable = false,unique = true,length = 100)
    private String email;

    @Column(nullable = false,length = 255)
    private String password;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @ManyToMany
    @JoinTable(name = "user_roles",
     joinColumns = @JoinColumn(name = "user_id"),
     inverseJoinColumns = @JoinColumn(name = "role_id"))
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    public boolean hasRole(RoleName roleName) {

        return roles.stream()

                .anyMatch(r -> r.getName().equals(roleName.name()));
    }
}
