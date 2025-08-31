package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission.Mission;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.role.Role;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="_user")
@EntityListeners(AuditingEntityListener.class)

@NamedQuery(name = UserConstants.FIND_USER_BY_EMAIL,
        query = "SELECT u FROM User u WHERE u.email = :email"
)
@NamedQuery(name = UserConstants.FIND_ALL_USERS_EXCEPT_SELF,
        query = "SELECT u FROM User u WHERE u.id != :publicId")
@NamedQuery(name = UserConstants.FIND_USER_BY_PUBLIC_ID,
        query = "SELECT u FROM User u WHERE u.id = :publicId")
public class User implements UserDetails, Principal {
    private static final int LAST_ACTIVATE_INTERVAL = 5;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String firstname;
    private String lastname;
    private LocalDate dateOfBirth;
    @Column(unique=true)
    private String email;
    private String password;
    private Boolean accountLocked;
    private Boolean enabled;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    private LocalDateTime lastSeen;

    @Enumerated(EnumType.STRING)
    private Skill skill;

    private Integer point;
    private Double hourEffected;
    private Integer missionCompleted;

    @Enumerated(EnumType.STRING)
    private Badge badge = Badge.NOVICE;
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Mission> missions = new ArrayList<>();
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roles;



    @CreatedDate
    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;
    @LastModifiedDate
    @Column(insertable = false)
    private LocalDateTime lastModifiedDate;

    @Override
    public String getName() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.roles
                .stream()
                .map( r -> new SimpleGrantedAuthority(r.getName()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !accountLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
    public String FullName(){
        return firstname + " " + lastname;
    }

    @Transient
    public Boolean isUserOnline(){
        return lastSeen != null && lastSeen.isAfter(LocalDateTime.now().minusMinutes(LAST_ACTIVATE_INTERVAL));
    }
    public void addPoints(int points) {
        this.point = (this.point == null ? 0 : this.point) + points;
        updateBadge();
    }

    public void addHours(double hours) {
        this.hourEffected = (this.hourEffected == null ? 0.0 : this.hourEffected) + hours;
    }

    public void incrementMissionsCompleted() {
        this.missionCompleted = (this.missionCompleted == null ? 0 : this.missionCompleted) + 1;
    }

    private void updateBadge() {
        if (point >= 500) {
            badge = Badge.LEGEND;
        } else if (point >= 200) {
            badge = Badge.CHAMPION;
        } else if (point >= 100) {
            badge = Badge.EXPLORER;
        } else if (point >= 50) {
            badge = Badge.BEGINNER;
        } else {
            badge = Badge.NOVICE;
        }
    }
    public String getStatsSummary() {
        return String.format("Points: %d | Heures: %.1f | Missions: %d | Badge: %s",
                point, hourEffected, missionCompleted, badge.getDisplayName());
    }
}
