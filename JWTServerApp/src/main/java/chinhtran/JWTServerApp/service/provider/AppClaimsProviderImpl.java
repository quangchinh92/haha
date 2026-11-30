package chinhtran.JWTServerApp.service.provider;

import static chinhtran.JWTServerApp.service.Guard.requireNotNull;
import static chinhtran.JWTServerApp.service.Guard.requireText;

import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.exceptions.BusinessException;
import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import chinhtran.JWTServerApp.repository.entity.UserAppEntity;
import chinhtran.JWTServerApp.service.UserAppService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AppClaimsProviderImpl implements AppClaimsProvider {

  private final UserAppService userAppService;

  @Autowired
  public AppClaimsProviderImpl(UserAppService userAppService) {
    this.userAppService = userAppService;
  }

  @Override
  public Map<String, Object> buildClaims(Long userId) {
    requireNotNull(userId, MessageKeys.Field.USER_ID);
    Map<String, Object> claims = new LinkedHashMap<>();
    claims.put(AppClaims.APPS, appsOf(userId));
    return claims;
  }

  @Override
  public Map<String, Object> buildClaims(Long userId, String appCode) {
    requireNotNull(userId, MessageKeys.Field.USER_ID);
    String code = requireText(appCode, MessageKeys.Field.APP_CODE).toUpperCase(Locale.ROOT);

    if (!userAppService.hasActiveAccess(userId, code)) {
      throw new BusinessException(
          MessageKeys.UserApp.ACCESS_DENIED, List.of(String.valueOf(userId), code));
    }
    Map<String, Object> claims = buildClaims(userId);
    claims.put(AppClaims.APP, code);
    claims.put(AppClaims.ROLES, userAppService.getRoleCodes(userId, code));
    return claims;
  }

  /** app code -> sorted role codes, for every usable membership (ordered by app name). */
  private Map<String, List<String>> appsOf(Long userId) {
    Map<String, List<String>> apps = new LinkedHashMap<>();
    for (UserAppEntity membership : userAppService.listUsableByUser(userId)) {
      List<String> roleCodes =
          membership.getRoles().stream().map(RoleEntity::getCode).sorted().toList();
      apps.put(membership.getApp().getCode(), roleCodes);
    }
    return apps;
  }
}
