package chinhtran.JWTServerApp.service;

import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import java.util.List;

/** Manages the roles defined inside an app. */
public interface RoleService {

  /** Creates a non-system role; the code is normalised to upper case and unique per app. */
  RoleEntity create(Long appId, String code, String name, String description);

  /** The code cannot be changed, because it is used in authorization checks. */
  RoleEntity update(Long roleId, String name, String description);

  RoleEntity getById(Long roleId);

  RoleEntity getByAppAndCode(Long appId, String code);

  List<RoleEntity> listByApp(Long appId);

  /**
   * @throws com.restaurant.exception.BusinessException for system roles or roles still assigned to
   *     users
   */
  void delete(Long roleId);
}
