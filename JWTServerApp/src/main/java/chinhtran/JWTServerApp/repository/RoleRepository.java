package chinhtran.JWTServerApp.repository;

import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Roles are defined per app; the role code is unique inside an app. */
@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

  @Query("select r from Role r where r.app.id = :appId order by r.name")
  List<RoleEntity> findByAppId(@Param("appId") Long appId);

  @Query("select r from Role r where r.app.id = :appId and r.code = :code")
  Optional<RoleEntity> findByAppIdAndCode(@Param("appId") Long appId, @Param("code") String code);

  @Query("select count(r) > 0 from Role r where r.app.id = :appId and r.code = :code")
  boolean existsByAppIdAndCode(@Param("appId") Long appId, @Param("code") String code);

  @Query("select r from Role r where r.app.id = :appId and r.code in :codes order by r.name")
  List<RoleEntity> findByAppIdAndCodeIn(
      @Param("appId") Long appId, @Param("codes") Collection<String> codes);

  /**
   * Loads the given roles but only those that belong to the app. Compare the result size with the
   * input size to detect roles from another app.
   */
  @Query("select r from Role r where r.app.id = :appId and r.id in :roleIds")
  List<RoleEntity> findByAppIdAndIdIn(
      @Param("appId") Long appId, @Param("roleIds") Collection<Long> roleIds);

  @Query("select r from Role r where r.app.id = :appId and r.system = true order by r.name")
  List<RoleEntity> findSystemRolesByAppId(@Param("appId") Long appId);

  /** How many memberships hold this role (use it to block deleting a role that is in use). */
  @Query("select count(ua) from UserApp ua join ua.roles r where r.id = :roleId")
  long countMembershipsByRoleId(@Param("roleId") Long roleId);
}
