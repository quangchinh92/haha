package chinhtran.JWTServerApp.utils;

import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.exceptions.SystemException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtils {

  public static final ObjectMapper mapper = new ObjectMapper();

  /**
   * Convert object to String.
   *
   * @param input
   * @return String
   */
  public static String writeValueAsString(Object input) {
    try {
      return mapper.writeValueAsString(input);
    } catch (JsonProcessingException e) {
      throw new SystemException(MessageKeys.Common.SYSTEM_ERROR);
    }
  }
}
