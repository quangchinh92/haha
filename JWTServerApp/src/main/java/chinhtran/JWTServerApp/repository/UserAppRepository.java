package chinhtran.JWTServerApp.repository;

import chinhtran.JWTServerApp.consts.MembershipStatus;
import chinhtran.JWTServerApp.repository.entity.UserAppEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Memberships (user <-> app, with roles).
 *
 * <p>Rule: a membership in the system app (app id 1) must never be SUSPENDED. Layers: the guarded
 * bulk queries below, @PrePersist/@PreUpdate in UserApp, and the MySQL triggers.
 *
 * <p>Bulk @Modifying queries must run inside a transaction (@Transactional on the service).
 */
@Repository
public interface UserAppRepository extends JpaRepository<UserAppEntity, Long> {

  // ------------------------------------------------------------------ lookups (roles fetched)

  @Query(
      "select ua from UserApp ua left join fetch ua.roles "
          + "where ua.user.id = :userId and ua.app.id = :appId")
  Optional<UserAppEntity> findByUserIdAndAppId(
      @Param("userId") Long userId, @Param("appId") Long appId);

  @Query("select count(ua) > 0 from UserApp ua where ua.user.id = :userId and ua.app.id = :appId")
  boolean existsByUserIdAndAppId(@Param("userId") Long userId, @Param("appId") Long appId);

  /** Every app the user belongs to, with app and roles initialised. */
  @Query(
      "select distinct ua from UserApp ua join fetch ua.app a left join fetch ua.roles "
          + "where ua.user.id = :userId order by a.name")
  List<UserAppEntity> findAllByUserId(@Param("userId") Long userId);

  /** Apps the user can currently use: membership ACTIVE and app active. */
  @Query(
      "select distinct ua from UserApp ua join fetch ua.app a left join fetch ua.roles "
          + "where ua.user.id = :userId "
          + "and ua.status = chinhtran.JWTServerApp.consts.MembershipStatus.ACTIVE and a.active = true "
          + "order by a.name")
  List<UserAppEntity> findUsableByUserId(@Param("userId") Long userId);

  /** All members of an app, with user and roles initialised. */
  @Query(
      "select distinct ua from UserApp ua join fetch ua.user left join fetch ua.roles "
          + "where ua.app.id = :appId")
  List<UserAppEntity> findAllByAppId(@Param("appId") Long appId);

  @Query(
      "select distinct ua from UserApp ua join fetch ua.user join ua.roles r "
          + "where ua.app.id = :appId and r.code = :roleCode")
  List<UserAppEntity> findByAppIdAndRoleCode(
      @Param("appId") Long appId, @Param("roleCode") String roleCode);

  @Query("select count(ua) from UserApp ua where ua.app.id = :appId")
  long countByAppId(@Param("appId") Long appId);

  // ------------------------------------------------------------------ authorization helpers

  /** True when the user has an ACTIVE membership in an ACTIVE app (looked up by app code). */
  @Query(
      "select count(ua) > 0 from UserApp ua "
          + "where ua.user.id = :userId and ua.app.code = :appCode and ua.app.active = true "
          + "and ua.status = chinhtran.JWTServerApp.consts.MembershipStatus.ACTIVE")
  boolean hasActiveAccess(@Param("userId") Long userId, @Param("appCode") String appCode);

  /** Role codes of the user in that app (empty when there is no usable membership). */
  @Query(
      "select r.code from UserApp ua join ua.roles r "
          + "where ua.user.id = :userId and ua.app.code = :appCode and ua.app.active = true "
          + "and ua.status = chinhtran.JWTServerApp.consts.MembershipStatus.ACTIVE order by r.code")
  List<String> findRoleCodes(@Param("userId") Long userId, @Param("appCode") String appCode);

  // ------------------------------------------------------------------ guarded status changes
  // Each returns the number of affected rows: 0 means "not found" OR "system app refused".

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      "update UserApp ua set ua.status = chinhtran.JWTServerApp.consts.MembershipStatus.ACTIVE "
          + "where ua.id = :id")
  int activate(@Param("id") Long id);

  /** Refuses memberships of the system app (app id 1). */
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      "update UserApp ua set ua.status = chinhtran.JWTServerApp.consts.MembershipStatus.SUSPENDED "
          + "where ua.id = :id and ua.app.id <> 1")
  int suspend(@Param("id") Long id);

  /** Suspends the user in every app EXCEPT the system app (app id 1). */
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      "update UserApp ua set ua.status = chinhtran.JWTServerApp.consts.MembershipStatus.SUSPENDED "
          + "where ua.user.id = :userId and ua.app.id <> 1 "
          + "and ua.status <> chinhtran.JWTServerApp.consts.MembershipStatus.SUSPENDED")
  int suspendAllByUserId(@Param("userId") Long userId);

  /** Generic setter; SUSPENDED is silently refused for the system app. */
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      "update UserApp ua set ua.status = :status "
          + "where ua.id = :id and (ua.app.id <> 1 or :status <> "
          + "chinhtran.JWTServerApp.consts.MembershipStatus.SUSPENDED)")
  int updateStatus(@Param("id") Long id, @Param("status") MembershipStatus status);
}
