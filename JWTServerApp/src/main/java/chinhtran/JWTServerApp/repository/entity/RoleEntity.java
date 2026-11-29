package chinhtran.JWTServerApp.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * A role that exists inside one app (e.g. ADMIN, MANAGER, STAFF). The same code may be reused in
 * different apps.
 */
@Entity(name = "Role")
@Table(
    name = "roles",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_roles_app_code",
            columnNames = {"app_id", "code"}))
@Getter
@Setter
@NoArgsConstructor
public class RoleEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID")
  private Long id;

  @Version
  @Column(name = "VERSION")
  private Long version; // optimistic locking

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "APP_ID", nullable = false)
  private AppEntity app;

  /** Technical name used in authorization checks, e.g. "ADMIN". */
  @Column(name = "CODE", nullable = false, length = 50)
  private String code;

  @Column(name = "NAME", nullable = false, length = 100)
  private String name;

  @Column(name = "DESCRIPTION", length = 500)
  private String description;

  /** Built-in roles that must not be deleted from the UI. */
  @Column(name = "IS_SYSTEM", nullable = false)
  private boolean system = false;

  @CreationTimestamp
  @Column(name = "CREATED_DATE", nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @UpdateTimestamp
  @Column(name = "UPDATED_DATE")
  private LocalDateTime updatedDate;

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || this.getClass() != o.getClass()) return false;
    RoleEntity other = (RoleEntity) o;
    return id != null && id.equals(other.getId());
  }

  @Override
  public int hashCode() {
    return this.getClass().hashCode();
  }
}
