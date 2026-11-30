package chinhtran.JWTServerApp.service.provider;

import java.util.Map;

/**
 * Builds the app-related claims to put into a JWT after the user has been authenticated.
 * Library-agnostic: it returns a plain map, so it works with jjwt, Nimbus, Spring's JwtEncoder, ...
 */
public interface AppClaimsProvider {

  /**
   * Claims for a general login: {@code apps} with every app the user can use right now (ACTIVE
   * membership in an active app), mapped to the user's role codes.
   */
  Map<String, Object> buildClaims(Long userId);

  /**
   * Claims for a login that targets one app: {@code apps} plus {@code app} and {@code roles}.
   *
   * @throws com.restaurant.exception.BusinessException when the user has no active access to that
   *     app, so no token should be issued
   */
  Map<String, Object> buildClaims(Long userId, String appCode);
}
