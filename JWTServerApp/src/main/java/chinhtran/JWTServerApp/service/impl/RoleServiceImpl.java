package chinhtran.JWTServerApp.service.impl;

import static chinhtran.JWTServerApp.service.Guard.*;

import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.exceptions.BusinessException;
import chinhtran.JWTServerApp.repository.AppRepository;
import chinhtran.JWTServerApp.repository.RoleRepository;
import chinhtran.JWTServerApp.repository.entity.AppEntity;
import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import chinhtran.JWTServerApp.service.RoleService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

  private final RoleRepository roles;
  private final AppRepository apps;

  @Autowired
  public RoleServiceImpl(RoleRepository roles, AppRepository apps) {
    this.roles = roles;
    this.apps = apps;
  }

  @Override
  @Transactional
  public RoleEntity create(Long appId, String code, String name, String description) {
    String c = requireCode(code, MessageKeys.Field.ROLE_CODE);
    String n = requireText(name, MessageKeys.Field.ROLE_NAME);
    AppEntity app =
        apps.findById(requireNotNull(appId, MessageKeys.Field.APP_ID))
            .orElseThrow(
                () ->
                    new BusinessException(
                        MessageKeys.Common.NOT_FOUND,
                        List.of(MessageKeys.Entity.APP, String.valueOf(appId))));
    if (roles.existsByAppIdAndCode(appId, c)) {
      throw new BusinessException(MessageKeys.Role.CODE_DUPLICATE, List.of(c, app.getCode()));
    }
    RoleEntity role = new RoleEntity();
    role.setApp(app);
    role.setCode(c);
    role.setName(n);
    role.setDescription(description);
    role.setSystem(false);
    return roles.save(role);
  }

  @Override
  @Transactional
  public RoleEntity update(Long roleId, String name, String description) {
    String n = requireText(name, MessageKeys.Field.ROLE_NAME);
    RoleEntity role = getOrThrow(roleId);
    role.setName(n);
    role.setDescription(description);
    return role;
  }

  @Override
  public RoleEntity getById(Long roleId) {
    return getOrThrow(roleId);
  }

  @Override
  public RoleEntity getByAppAndCode(Long appId, String code) {
    String c = requireCode(code, MessageKeys.Field.ROLE_CODE);
    return roles
        .findByAppIdAndCode(requireNotNull(appId, MessageKeys.Field.APP_ID), c)
        .orElseThrow(
            () ->
                new BusinessException(
                    MessageKeys.Role.NOT_FOUND_IN_APP, List.of(c, String.valueOf(appId))));
  }

  @Override
  public List<RoleEntity> listByApp(Long appId) {
    if (!apps.existsById(requireNotNull(appId, MessageKeys.Field.APP_ID))) {
      throw new BusinessException(
          MessageKeys.Common.NOT_FOUND, List.of(MessageKeys.Entity.APP, String.valueOf(appId)));
    }
    return roles.findByAppId(appId);
  }

  @Override
  @Transactional
  public void delete(Long roleId) {
    RoleEntity role = getOrThrow(roleId);
    if (role.isSystem()) {
      throw new BusinessException(MessageKeys.Role.DELETE_SYSTEM, List.of(role.getCode()));
    }
    long inUse = roles.countMembershipsByRoleId(roleId);
    if (inUse > 0) {
      throw new BusinessException(
          MessageKeys.Role.DELETE_IN_USE, List.of(role.getCode(), String.valueOf(inUse)));
    }
    roles.delete(role);
  }

  private RoleEntity getOrThrow(Long roleId) {
    requireNotNull(roleId, MessageKeys.Field.ROLE_ID);
    return roles
        .findById(roleId)
        .orElseThrow(
            () ->
                new BusinessException(
                    MessageKeys.Common.NOT_FOUND,
                    List.of(MessageKeys.Entity.ROLE, String.valueOf(roleId))));
  }
}
