package chinhtran.JWTServerApp.consts;

import lombok.Getter;

public enum USER_TYPE {
  ADMIN(1),
  USER(2),
  AGENCY(3);

  @Getter private Integer value;

  USER_TYPE(Integer value) {
    this.value = value;
  }
}
