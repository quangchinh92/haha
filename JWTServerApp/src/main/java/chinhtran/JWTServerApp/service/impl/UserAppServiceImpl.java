package chinhtran.JWTServerApp.service.impl;

import static chinhtran.JWTServerApp.service.Guard.*;

import chinhtran.JWTServerApp.consts.MembershipStatus;
import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.exceptions.BusinessException;
import chinhtran.JWTServerApp.repository.AppRepository;
import chinhtran.JWTServerApp.repository.RoleRepository;
import chinhtran.JWTServerApp.repository.UserAppRepository;
import chinhtran.JWTServerApp.repository.entity.AppEntity;
import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import chinhtran.JWTServerApp.repository.entity.UserAppEntity;
import chinhtran.JWTServerApp.repository.entity.UserEntity;
import chinhtran.JWTServerApp.service.UserAppService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserAppServiceImpl implements UserAppService {

  private final UserAppRepository memberships;
  private final AppRepository apps;
  private final RoleRepository roles;

  /**
   * Only used to load the existing User entity. If you have a UserRepository, inject it and call
   * findById instead.
   */
  @PersistenceContext private EntityManager entityManager;

  @Autowired
  public UserAppServiceImpl(
      UserAppRepository memberships, AppRepository apps, RoleRepository roles) {
    this.memberships = memberships;
    this.apps = apps;
    this.roles = roles;
  }

  // ===================================================================== grant / revoke

  @Override
  @Transactional
  public UserAppEntity grantAccess(Long userId, Long appId, Set<Long> roleIds) {
    UserEntity user = requireUser(userId);
    AppEntity app =
        apps.findById(requireNotNull(appId, MessageKeys.Field.APP_ID))
            .orElseThrow(
                () ->
                    new BusinessException(
                        MessageKeys.Common.NOT_FOUND,
                        List.of(MessageKeys.Entity.APP, String.valueOf(appId))));
    if (!app.isActive()) {
      throw new BusinessException(MessageKeys.App.INACTIVE, List.of(app.getCode()));
    }
    if (memberships.existsByUserIdAndAppId(userId, appId)) {
      throw new BusinessException(MessageKeys.UserApp.ACCESS_DUPLICATE, List.of(app.getCode()));
    }

    UserAppEntity membership = new UserAppEntity();
    membership.setUser(user);
    membership.setApp(app);
    membership.setStatus(MembershipStatus.ACTIVE);
    loadRoles(appId, roleIds).forEach(membership::addRole);
    return memberships.save(membership);
  }

  @Override
  @Transactional
  public void revokeAccess(Long userId, Long appId) {
    memberships.delete(getMembershipOrThrow(userId, appId));
  }

  // ===================================================================== roles

  @Override
  @Transactional
  public UserAppEntity replaceRoles(Long userId, Long appId, Set<Long> roleIds) {
    UserAppEntity membership = getMembershipOrThrow(userId, appId);
    List<RoleEntity> newRoles = loadRoles(appId, roleIds);
    membership.getRoles().clear();
    newRoles.forEach(membership::addRole);
    return membership;
  }

  @Override
  @Transactional
  public UserAppEntity addRole(Long userId, Long appId, Long roleId) {
    requireNotNull(roleId, MessageKeys.Field.ROLE_ID);
    UserAppEntity membership = getMembershipOrThrow(userId, appId);
    loadRoles(appId, Set.of(roleId)).forEach(membership::addRole);
    return membership;
  }

  @Override
  @Transactional
  public UserAppEntity removeRole(Long userId, Long appId, Long roleId) {
    requireNotNull(roleId, MessageKeys.Field.ROLE_ID);
    UserAppEntity membership = getMembershipOrThrow(userId, appId);
    membership.getRoles().removeIf(r -> roleId.equals(r.getId()));
    return membership;
  }

  // ===================================================================== status

  @Override
  @Transactional
  public UserAppEntity suspend(Long userId, Long appId) {
    UserAppEntity membership = getMembershipOrThrow(userId, appId);
    if (Long.valueOf(AppEntity.SYSTEM_APP_ID).equals(appId)) {
      throw new BusinessException(
          MessageKeys.UserApp.SUSPEND_SYSTEM, List.of(String.valueOf(AppEntity.SYSTEM_APP_ID)));
    }
    memberships.suspend(membership.getId());
    return getMembershipOrThrow(userId, appId);
  }

  @Override
  @Transactional
  public UserAppEntity activate(Long userId, Long appId) {
    UserAppEntity membership = getMembershipOrThrow(userId, appId);
    memberships.activate(membership.getId());
    return getMembershipOrThrow(userId, appId);
  }

  @Override
  @Transactional
  public int suspendAllForUser(Long userId) {
    requireUser(userId);
    return memberships.suspendAllByUserId(userId);
  }

  // ===================================================================== queries

  @Override
  public UserAppEntity getMembership(Long userId, Long appId) {
    return getMembershipOrThrow(userId, appId);
  }

  @Override
  public List<UserAppEntity> listByUser(Long userId) {
    return memberships.findAllByUserId(requireNotNull(userId, MessageKeys.Field.USER_ID));
  }

  @Override
  public List<UserAppEntity> listUsableByUser(Long userId) {
    return memberships.findUsableByUserId(requireNotNull(userId, MessageKeys.Field.USER_ID));
  }

  @Override
  public List<UserAppEntity> listByApp(Long appId) {
    if (!apps.existsById(requireNotNull(appId, MessageKeys.Field.APP_ID))) {
      throw new BusinessException(
          MessageKeys.Common.NOT_FOUND, List.of(MessageKeys.Entity.APP, String.valueOf(appId)));
    }
    return memberships.findAllByAppId(appId);
  }

  @Override
  public List<UserAppEntity> listByAppAndRole(Long appId, String roleCode) {
    return memberships.findByAppIdAndRoleCode(
        requireNotNull(appId, MessageKeys.Field.APP_ID),
        requireCode(roleCode, MessageKeys.Field.ROLE_CODE));
  }

  @Override
  public boolean hasActiveAccess(Long userId, String appCode) {
    return memberships.hasActiveAccess(
        requireNotNull(userId, MessageKeys.Field.USER_ID), normalize(appCode));
  }

  @Override
  public List<String> getRoleCodes(Long userId, String appCode) {
    return memberships.findRoleCodes(
        requireNotNull(userId, MessageKeys.Field.USER_ID), normalize(appCode));
  }

  // ===================================================================== helpers

  private UserAppEntity getMembershipOrThrow(Long userId, Long appId) {
    requireNotNull(userId, MessageKeys.Field.USER_ID);
    requireNotNull(appId, MessageKeys.Field.APP_ID);
    return memberships
        .findByUserIdAndAppId(userId, appId)
        .orElseThrow(
            () ->
                new BusinessException(
                    MessageKeys.UserApp.NOT_FOUND,
                    List.of(String.valueOf(userId), String.valueOf(appId))));
  }

  private UserEntity requireUser(Long userId) {
    requireNotNull(userId, MessageKeys.Field.USER_ID);
    UserEntity user = entityManager.find(UserEntity.class, userId);
    if (user == null) {
      throw new BusinessException(
          MessageKeys.Common.NOT_FOUND, List.of(MessageKeys.Entity.USER, String.valueOf(userId)));
    }
    return user;
  }

  /** Loads the roles and checks that all of them exist and belong to the app. */
  private List<RoleEntity> loadRoles(Long appId, Set<Long> roleIds) {
    if (roleIds == null || roleIds.isEmpty()) {
      return List.of();
    }
    List<RoleEntity> found = roles.findByAppIdAndIdIn(appId, roleIds);
    if (found.size() != roleIds.size()) {
      throw new BusinessException(MessageKeys.Role.INVALID_SELECTION);
    }
    return found;
  }

  private String normalize(String appCode) {
    return requireText(appCode, MessageKeys.Field.APP_CODE).toUpperCase(Locale.ROOT);
  }
}
