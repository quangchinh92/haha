package chinhtran.JWTServerApp.repository.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * An application/system that users can be given access to (e.g. "ADMIN_PORTAL", "BOOKING_WEB",
 * "KITCHEN_DISPLAY").
 */
@Entity
@Table(
    name = "apps",
    uniqueConstraints = @UniqueConstraint(name = "uk_apps_code", columnNames = "code"))
@Getter
@Setter
@NoArgsConstructor
public class AppEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Id of the built-in system app. It can never be deleted or deactivated. */
  public static final long SYSTEM_APP_ID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID")
  private Long id;

  @Version
  @Column(name = "VERSION")
  private Long version; // optimistic locking

  /** Stable technical identifier, e.g. "ADMIN_PORTAL". Never changes after creation. */
  @Column(name = "CODE", nullable = false, updatable = false, length = 50)
  private String code;

  @Column(name = "NAME", nullable = false, length = 150)
  private String name;

  @Column(name = "DESCRIPTION", length = 500)
  private String description;

  @Column(name = "ACTIVE", nullable = false)
  private boolean active = true;

  @CreationTimestamp
  @Column(name = "CREATED_DATE", nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @UpdateTimestamp
  @Column(name = "UPDATED_DATE")
  private LocalDateTime updatedDate;

  /** Roles are defined per app. */
  @OneToMany(mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<RoleEntity> roles = new ArrayList<>();

  /** Users that have access to this app. */
  @OneToMany(mappedBy = "app")
  private Set<UserAppEntity> memberships = new HashSet<>();

  public boolean isSystemApp() {
    return id != null && id == SYSTEM_APP_ID;
  }

  @PreUpdate
  void guardSystemAppUpdate() {
    if (isSystemApp() && !active) {
      throw new IllegalStateException(
          "System app (id " + SYSTEM_APP_ID + ") cannot be deactivated");
    }
  }

  @PreRemove
  void guardSystemAppRemove() {
    if (isSystemApp()) {
      throw new IllegalStateException("System app (id " + SYSTEM_APP_ID + ") cannot be deleted");
    }
  }

  public void addRole(RoleEntity role) {
    roles.add(role);
    role.setApp(this);
  }

  public void removeRole(RoleEntity role) {
    roles.remove(role);
    role.setApp(null);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || this.getClass() != o.getClass()) return false;
    AppEntity other = (AppEntity) o;
    return id != null && id.equals(other.getId());
  }

  @Override
  public int hashCode() {
    return this.getClass().hashCode();
  }
}
