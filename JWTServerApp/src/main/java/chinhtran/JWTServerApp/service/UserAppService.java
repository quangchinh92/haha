package chinhtran.JWTServerApp.service;

import chinhtran.JWTServerApp.repository.entity.UserAppEntity;
import java.util.List;
import java.util.Set;

/**
 * Manages which users can use which apps and with which roles (multi-user, multi-app). Memberships
 * of the system app (id 1) can never be suspended.
 */
public interface UserAppService {

  // ----- grant / revoke -----

  /**
   * Gives the user access to an active app with the given roles (which must belong to that app).
   */
  UserAppEntity grantAccess(Long userId, Long appId, Set<Long> roleIds);

  void revokeAccess(Long userId, Long appId);

  // ----- roles -----

  /** Replaces all roles of the membership. */
  UserAppEntity replaceRoles(Long userId, Long appId, Set<Long> roleIds);

  UserAppEntity addRole(Long userId, Long appId, Long roleId);

  UserAppEntity removeRole(Long userId, Long appId, Long roleId);

  // ----- status -----

  /**
   * @throws com.restaurant.exception.BusinessException for the system app (id 1)
   */
  UserAppEntity suspend(Long userId, Long appId);

  UserAppEntity activate(Long userId, Long appId);

  /** Suspends the user in every app except the system app; returns how many memberships changed. */
  int suspendAllForUser(Long userId);

  // ----- queries -----

  UserAppEntity getMembership(Long userId, Long appId);

  List<UserAppEntity> listByUser(Long userId);

  /** Memberships the user can use right now (membership ACTIVE and app active). */
  List<UserAppEntity> listUsableByUser(Long userId);

  List<UserAppEntity> listByApp(Long appId);

  List<UserAppEntity> listByAppAndRole(Long appId, String roleCode);

  boolean hasActiveAccess(Long userId, String appCode);

  List<String> getRoleCodes(Long userId, String appCode);
}
