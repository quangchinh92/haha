package chinhtran.JWTServerApp.repository.entity;

import chinhtran.JWTServerApp.consts.MembershipStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Membership: "this user has access to this app", with the roles the user holds in that app. This
 * is what makes the model multi-user and multi-app: User 1 --- N UserApp N --- 1 App, and UserApp N
 * --- N Role.
 */
@Entity(name = "UserApp")
@Table(
    name = "user_apps",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_user_apps_user_app",
            columnNames = {"user_id", "app_id"}),
    indexes = {
      @Index(name = "idx_user_apps_user", columnList = "user_id"),
      @Index(name = "idx_user_apps_app", columnList = "app_id")
    })
@Getter
@Setter
@NoArgsConstructor
public class UserAppEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID")
  private Long id;

  @Version
  @Column(name = "VERSION")
  private Long version; // optimistic locking

  /** User must implement Serializable too, otherwise this class cannot be serialized. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "USER_ID", nullable = false)
  private UserEntity user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "APP_ID", nullable = false)
  private AppEntity app;

  @Enumerated(EnumType.STRING)
  @Column(name = "STATUS", nullable = false, length = 30)
  private MembershipStatus status = MembershipStatus.ACTIVE;

  @CreationTimestamp
  @Column(name = "GRANTED_DATE", nullable = false, updatable = false)
  private LocalDateTime grantedDate;

  @CreationTimestamp
  @Column(name = "CREATED_DATE", nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @UpdateTimestamp
  @Column(name = "UPDATED_DATE")
  private LocalDateTime updatedDate;

  /** Roles held in THIS app; every role must belong to {@link #app}. */
  @ManyToMany
  @JoinTable(
      name = "user_app_roles",
      joinColumns = @JoinColumn(name = "user_app_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<RoleEntity> roles = new HashSet<>();

  public void addRole(RoleEntity role) {
    if (app != null && role.getApp() != null && !app.getId().equals(role.getApp().getId())) {
      throw new IllegalArgumentException(
          "Role " + role.getCode() + " does not belong to app " + app.getCode());
    }
    roles.add(role);
  }

  public void removeRole(RoleEntity role) {
    roles.remove(role);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || this.getClass() != o.getClass()) return false;
    UserAppEntity other = (UserAppEntity) o;
    return id != null && id.equals(other.getId());
  }

  @Override
  public int hashCode() {
    return this.getClass().hashCode();
  }
}
