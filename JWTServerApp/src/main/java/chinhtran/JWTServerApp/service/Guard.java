package chinhtran.JWTServerApp.service;

import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.exceptions.BusinessException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Small input-validation helpers. */
public final class Guard {

  private static final Pattern CODE = Pattern.compile("^[A-Z][A-Z0-9_]{1,49}$");

  private Guard() {}

  public static String requireText(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new BusinessException(MessageKeys.Common.REQUIRED, List.of(field));
    }
    return value.trim();
  }

  public static <T> T requireNotNull(T value, String field) {
    if (value == null) {
      throw new BusinessException(MessageKeys.Common.REQUIRED, List.of(field));
    }
    return value;
  }

  public static void require(boolean condition, String message) {
    if (!condition) {
      throw new BusinessException(message);
    }
  }

  /** Trims and upper-cases; must be 2-50 chars: A-Z, 0-9, underscore, starting with a letter. */
  public static String requireCode(String value, String field) {
    String code = requireText(value, field).toUpperCase(Locale.ROOT);
    if (!CODE.matcher(code).matches()) {
      throw new BusinessException(MessageKeys.Common.CODE_INVALID, List.of(field));
    }
    return code;
  }
}
