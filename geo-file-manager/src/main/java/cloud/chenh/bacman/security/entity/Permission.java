package cloud.chenh.bacman.security.entity;

import cloud.chenh.bacman.data.annotation.DataInfo;
import cloud.chenh.bacman.data.base.BaseEntity;
import cloud.chenh.bacman.data.view.JsonViews;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@DataInfo("权限")
@Getter
@Setter
@Entity
@Table(name = "security_permission")
public class Permission extends BaseEntity {

    @DataInfo("权限名")
    @JsonView(JsonViews.User.class)
    @Column(nullable = false, unique = true)
    private String name;

    @DataInfo("角色")
    @JsonIgnore
    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.EAGER)
    @JoinTable(
            name = "security_role_permission",
            joinColumns = @JoinColumn(name = "permission_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

}
