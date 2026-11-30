package chinhtran.JWTServerApp.service.impl;

import chinhtran.JWTServerApp.consts.CLAIMS;
import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.controller.auths.model.AuthenticationPostReq;
import chinhtran.JWTServerApp.controller.auths.model.AuthenticationPostRes;
import chinhtran.JWTServerApp.exceptions.AuthenticationException;
import chinhtran.JWTServerApp.repository.UserRepository;
import chinhtran.JWTServerApp.repository.entity.UserEntity;
import chinhtran.JWTServerApp.service.AESService;
import chinhtran.JWTServerApp.service.AuthenticationService;
import chinhtran.JWTServerApp.service.JwtService;
import chinhtran.JWTServerApp.service.provider.AppClaimsProvider;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

  public final UserRepository userRepository;
  public final AESService aesService;
  public final JwtService jwtService;
  public final AppClaimsProvider appClaimsProvider;

  @Autowired
  public AuthenticationServiceImpl(
      UserRepository userRepository,
      AESService aesService,
      JwtService jwtService,
      AppClaimsProvider appClaimsProvider) {
    this.userRepository = userRepository;
    this.aesService = aesService;
    this.jwtService = jwtService;
    this.appClaimsProvider = appClaimsProvider;
  }

  /**
   * Authenticate user.
   *
   * @param req AuthenticationPostReq
   * @return AuthenticationPostRes
   */
  @Override
  public AuthenticationPostRes authenticate(AuthenticationPostReq req) {
    // Get user from DB
    UserEntity user =
        userRepository
            .findByUsernameAndPassword(req.getUsername(), aesService.encrypt(req.getPassword()))
            .orElseThrow(() -> new AuthenticationException(MessageKeys.Authentication.LOGIN_FAIL));

    // Create claims
    Map<String, Object> claims = appClaimsProvider.buildClaims(user.getId());
    claims.put(CLAIMS.USER_ID.getValue(), user.getId());
    claims.put(CLAIMS.UPDATED_PASSWORD_DATE.getValue(), user.getUpdatedPasswordDate());

    // return response
    return AuthenticationPostRes.builder()
        .jwt(jwtService.generateTokenWithClaims(user.getUsername(), claims))
        .username(user.getUsername())
        .build();
  }
}
