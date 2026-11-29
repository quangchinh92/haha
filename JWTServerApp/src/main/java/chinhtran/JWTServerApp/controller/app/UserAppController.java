package chinhtran.JWTServerApp.controller.app;

import chinhtran.JWTServerApp.consts.MembershipStatus;
import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import chinhtran.JWTServerApp.repository.entity.UserAppEntity;
import chinhtran.JWTServerApp.service.UserAppService;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Multi-user / multi-app access: which user can use which app, with which roles. Memberships of the
 * system app (id 1) can never be suspended.
 */
@RestController
@RequestMapping("/api")
public class UserAppController {

  private final UserAppService userAppService;

  @Autowired
  public UserAppController(UserAppService userAppService) {
    this.userAppService = userAppService;
  }

  // ------------------------------------------------------------------ grant / revoke

  /** Gives a user access to an app with the given roles (which must belong to that app). */
  @PostMapping("/apps/{appId}/members")
  public ResponseEntity<MembershipResponse> grantAccess(
      @PathVariable("appId") Long appId, @RequestBody GrantAccessRequest request) {
    UserAppEntity ua = userAppService.grantAccess(request.userId(), appId, request.roleIds());
    return ResponseEntity.created(URI.create("/api/users/" + request.userId() + "/apps/" + appId))
        .body(MembershipResponse.from(ua));
  }

  @DeleteMapping("/apps/{appId}/members/{userId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void revokeAccess(@PathVariable("appId") Long appId, @PathVariable("userId") Long userId) {
    userAppService.revokeAccess(userId, appId);
  }

  // ------------------------------------------------------------------ queries

  /** Members of an app; roleCode is an optional filter. */
  @GetMapping("/apps/{appId}/members")
  public List<MemberResponse> listMembers(
      @PathVariable("appId") Long appId,
      @RequestParam(value = "roleCode", required = false) String roleCode) {
    List<UserAppEntity> members =
        (roleCode != null && !roleCode.isBlank())
            ? userAppService.listByAppAndRole(appId, roleCode)
            : userAppService.listByApp(appId);
    return members.stream().map(MemberResponse::from).toList();
  }

  /** Apps of a user; usableOnly keeps ACTIVE memberships of active apps. */
  @GetMapping("/users/{userId}/apps")
  public List<UserAppSummary> listUserApps(
      @PathVariable("userId") Long userId,
      @RequestParam(value = "usableOnly", defaultValue = "false") boolean usableOnly) {
    List<UserAppEntity> list =
        usableOnly ? userAppService.listUsableByUser(userId) : userAppService.listByUser(userId);
    return list.stream().map(UserAppSummary::from).toList();
  }

  @GetMapping("/users/{userId}/apps/{appId}")
  public MembershipResponse getMembership(
      @PathVariable("userId") Long userId, @PathVariable("appId") Long appId) {
    return MembershipResponse.from(userAppService.getMembership(userId, appId));
  }

  /** Authorization check: ACTIVE membership in an active app, looked up by app code. */
  @GetMapping("/users/{userId}/apps/code/{appCode}/access")
  public AccessResponse hasAccess(
      @PathVariable("userId") Long userId, @PathVariable("appCode") String appCode) {
    return new AccessResponse(userAppService.hasActiveAccess(userId, appCode));
  }

  @GetMapping("/users/{userId}/apps/code/{appCode}/roles")
  public List<String> roleCodes(
      @PathVariable("userId") Long userId, @PathVariable("appCode") String appCode) {
    return userAppService.getRoleCodes(userId, appCode);
  }

  // ------------------------------------------------------------------ roles

  /** Replaces all roles of the membership. */
  @PutMapping("/users/{userId}/apps/{appId}/roles")
  public MembershipResponse replaceRoles(
      @PathVariable("userId") Long userId,
      @PathVariable("appId") Long appId,
      @RequestBody RolesRequest request) {
    return MembershipResponse.from(userAppService.replaceRoles(userId, appId, request.roleIds()));
  }

  @PostMapping("/users/{userId}/apps/{appId}/roles/{roleId}")
  public MembershipResponse addRole(
      @PathVariable("userId") Long userId,
      @PathVariable("appId") Long appId,
      @PathVariable("roleId") Long roleId) {
    return MembershipResponse.from(userAppService.addRole(userId, appId, roleId));
  }

  @DeleteMapping("/users/{userId}/apps/{appId}/roles/{roleId}")
  public MembershipResponse removeRole(
      @PathVariable("userId") Long userId,
      @PathVariable("appId") Long appId,
      @PathVariable("roleId") Long roleId) {
    return MembershipResponse.from(userAppService.removeRole(userId, appId, roleId));
  }

  // ------------------------------------------------------------------ status

  /** Refused for the system app (id 1). */
  @PostMapping("/users/{userId}/apps/{appId}/suspend")
  public MembershipResponse suspend(
      @PathVariable("userId") Long userId, @PathVariable("appId") Long appId) {
    return MembershipResponse.from(userAppService.suspend(userId, appId));
  }

  @PostMapping("/users/{userId}/apps/{appId}/activate")
  public MembershipResponse activate(
      @PathVariable("userId") Long userId, @PathVariable("appId") Long appId) {
    return MembershipResponse.from(userAppService.activate(userId, appId));
  }

  /** Suspends the user in every app except the system app. */
  @PostMapping("/users/{userId}/suspend-all")
  public SuspendAllResponse suspendAll(@PathVariable("userId") Long userId) {
    return new SuspendAllResponse(userAppService.suspendAllForUser(userId));
  }

  // ================================================================== DTOs

  /** roleIds may be empty or omitted. */
  public record GrantAccessRequest(Long userId, Set<Long> roleIds) {}

  public record RolesRequest(Set<Long> roleIds) {}

  public record AccessResponse(boolean hasAccess) {}

  public record SuspendAllResponse(int suspended) {}

  public record RoleSummary(Long id, String code, String name) {
    static RoleSummary from(RoleEntity r) {
      return new RoleSummary(r.getId(), r.getCode(), r.getName());
    }
  }

  private static List<RoleSummary> roles(UserAppEntity ua) {
    return ua.getRoles().stream()
        .sorted(Comparator.comparing(RoleEntity::getCode))
        .map(RoleSummary::from)
        .toList();
  }

  /** One membership, identified by user and app ids. */
  public record MembershipResponse(
      Long id,
      Long userId,
      Long appId,
      MembershipStatus status,
      LocalDateTime grantedAt,
      List<RoleSummary> roleList) {
    static MembershipResponse from(UserAppEntity ua) {
      return new MembershipResponse(
          ua.getId(),
          ua.getUser().getId(),
          ua.getApp().getId(),
          ua.getStatus(),
          ua.getGrantedDate(),
          roles(ua));
    }
  }

  /** Member of an app (the app is implied by the URL). */
  public record MemberResponse(
      Long id,
      Long userId,
      MembershipStatus status,
      LocalDateTime grantedAt,
      List<RoleSummary> roleList) {
    static MemberResponse from(UserAppEntity ua) {
      return new MemberResponse(
          ua.getId(), ua.getUser().getId(), ua.getStatus(), ua.getGrantedDate(), roles(ua));
    }
  }

  /** An app of a user, with app details (the app is fetched by these queries). */
  public record UserAppSummary(
      Long id,
      Long appId,
      String appCode,
      String appName,
      boolean appActive,
      MembershipStatus status,
      LocalDateTime grantedAt,
      List<RoleSummary> roleList) {
    static UserAppSummary from(UserAppEntity ua) {
      return new UserAppSummary(
          ua.getId(),
          ua.getApp().getId(),
          ua.getApp().getCode(),
          ua.getApp().getName(),
          ua.getApp().isActive(),
          ua.getStatus(),
          ua.getGrantedDate(),
          roles(ua));
    }
  }
}
