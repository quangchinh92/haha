package chinhtran.JWTServerApp.repository;

import chinhtran.JWTServerApp.repository.entity.AppEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Repository for {@link AppEntity}.
 *
 * <p>Deliberately extends the marker {@link Repository} and NOT JpaRepository, so the inherited
 * deleteById/delete/deleteAll methods do not exist: the only way to delete an app is {@link
 * #deleteAppById(Long)}, which refuses the system app (id 1).
 *
 * <p>Rule: app id 1 is the system app and must never be deleted or deactivated. Layers: these
 * guarded queries, @PreRemove/@PreUpdate in App, and the MySQL triggers
 * (sql/system_app_protection_mysql.sql).
 *
 * <p>Bulk @Modifying queries must run inside a transaction (@Transactional on the service).
 */
@org.springframework.stereotype.Repository
public interface AppRepository extends Repository<AppEntity, Long> {

  // ------------------------------------------------------------------ create / read

  <S extends AppEntity> S save(S app);

  Optional<AppEntity> findById(Long id);

  boolean existsById(Long id);

  long count();

  @Query("select a from App a where a.code = :code")
  Optional<AppEntity> findByCode(@Param("code") String code);

  @Query("select count(a) > 0 from App a where a.code = :code")
  boolean existsByCode(@Param("code") String code);

  @Query("select a from App a order by a.id")
  List<AppEntity> findAllApps();

  @Query("select a from App a where a.active = true order by a.name")
  List<AppEntity> findAllActive();

  @Query(value = "select a from App a", countQuery = "select count(a) from App a")
  Page<AppEntity> findPage(Pageable pageable);

  @Query(
      "select a from App a "
          + "where lower(a.code) like lower(concat('%', :keyword, '%')) "
          + "   or lower(a.name) like lower(concat('%', :keyword, '%')) "
          + "order by a.name")
  List<AppEntity> search(@Param("keyword") String keyword);

  // ------------------------------------------------------------------ guarded changes
  // Each returns the number of affected rows: 0 means "not found" OR "system app refused".

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("update App a set a.active = true where a.id = :appId")
  int activate(@Param("appId") Long appId);

  /** Refuses the system app (id 1). */
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("update App a set a.active = false where a.id = :appId and a.id <> 1")
  int deactivate(@Param("appId") Long appId);

  /**
   * Refuses the system app (id 1). Roles and memberships of the app are removed by the ON DELETE
   * CASCADE foreign keys (a bulk query does not trigger JPA cascades).
   */
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("delete from App a where a.id = :appId and a.id <> 1")
  int deleteAppById(@Param("appId") Long appId);
}
