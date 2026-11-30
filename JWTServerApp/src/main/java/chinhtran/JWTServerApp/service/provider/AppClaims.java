package chinhtran.JWTServerApp.service.provider;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Names of the app-related JWT claims, plus helpers to read them back from a parsed token.
 *
 * <p>Example payload:
 *
 * <pre>
 * {
 *   "sub":   "42",
 *   "apps":  { "ADMIN_PORTAL": ["ADMIN", "MANAGER"], "BOOKING_WEB": ["CUSTOMER"] },
 *   "app":   "ADMIN_PORTAL",
 *   "roles": ["ADMIN", "MANAGER"]
 * }
 * </pre>
 *
 * apps - every app the user can use right now: app code -> role codes in that app app - the app
 * this token was issued for (only when the login targets one app) roles - the user's roles in
 * {@code app}, handy for method-level security checks
 */
public final class AppClaims {

  public static final String APPS = "apps";
  public static final String APP = "app";
  public static final String ROLES = "roles";

  private AppClaims() {}

  /** The "apps" claim as app code -> role codes; empty when missing or malformed. */
  public static Map<String, List<String>> appsOf(Map<String, ?> claims) {
    Object raw = claims == null ? null : claims.get(APPS);
    if (!(raw instanceof Map<?, ?> map)) {
      return Map.of();
    }
    Map<String, List<String>> result = new LinkedHashMap<>();
    for (Map.Entry<?, ?> entry : map.entrySet()) {
      List<String> roles = new ArrayList<>();
      if (entry.getValue() instanceof Collection<?> values) {
        for (Object value : values) {
          if (value != null) {
            roles.add(value.toString());
          }
        }
      }
      result.put(String.valueOf(entry.getKey()), roles);
    }
    return result;
  }

  /** The app the token was issued for, or null. */
  public static String currentApp(Map<String, ?> claims) {
    Object value = claims == null ? null : claims.get(APP);
    return value == null ? null : value.toString();
  }

  public static boolean hasAccess(Map<String, ?> claims, String appCode) {
    return appCode != null && appsOf(claims).containsKey(normalize(appCode));
  }

  /** Roles of the user in the given app (empty when no access). */
  public static List<String> rolesOf(Map<String, ?> claims, String appCode) {
    if (appCode == null) {
      return List.of();
    }
    return appsOf(claims).getOrDefault(normalize(appCode), List.of());
  }

  public static boolean hasRole(Map<String, ?> claims, String appCode, String roleCode) {
    return roleCode != null
        && rolesOf(claims, appCode).contains(roleCode.trim().toUpperCase(Locale.ROOT));
  }

  private static String normalize(String appCode) {
    return appCode.trim().toUpperCase(Locale.ROOT);
  }
}
