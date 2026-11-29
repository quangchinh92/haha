package chinhtran.JWTServerApp.controller.app;

import chinhtran.JWTServerApp.repository.entity.RoleEntity;
import chinhtran.JWTServerApp.service.RoleService;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Role management: roles are defined inside an app. */
@RestController
@RequestMapping("/api")
public class RoleController {

  private final RoleService roleService;

  @Autowired
  public RoleController(RoleService roleService) {
    this.roleService = roleService;
  }

  @PostMapping("/apps/{appId}/roles")
  public ResponseEntity<RoleResponse> create(
      @PathVariable("appId") Long appId, @RequestBody CreateRoleRequest request) {
    RoleEntity role =
        roleService.create(appId, request.code(), request.name(), request.description());
    return ResponseEntity.created(URI.create("/api/roles/" + role.getId()))
        .body(RoleResponse.from(role));
  }

  @GetMapping("/apps/{appId}/roles")
  public List<RoleResponse> listByApp(@PathVariable("appId") Long appId) {
    return roleService.listByApp(appId).stream().map(RoleResponse::from).toList();
  }

  @GetMapping("/apps/{appId}/roles/{code}")
  public RoleResponse getByAppAndCode(
      @PathVariable("appId") Long appId, @PathVariable("code") String code) {
    return RoleResponse.from(roleService.getByAppAndCode(appId, code));
  }

  @GetMapping("/roles/{id}")
  public RoleResponse getById(@PathVariable("id") Long id) {
    return RoleResponse.from(roleService.getById(id));
  }

  /** The code cannot be changed, because it is used in authorization checks. */
  @PutMapping("/roles/{id}")
  public RoleResponse update(@PathVariable("id") Long id, @RequestBody UpdateRoleRequest request) {
    return RoleResponse.from(roleService.update(id, request.name(), request.description()));
  }

  /** Refused for system roles and for roles still assigned to users. */
  @DeleteMapping("/roles/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("id") Long id) {
    roleService.delete(id);
  }

  // ================================================================== DTOs

  public record CreateRoleRequest(String code, String name, String description) {}

  public record UpdateRoleRequest(String name, String description) {}

  public record RoleResponse(
      Long id,
      Long appId,
      String code,
      String name,
      String description,
      boolean system,
      LocalDateTime createdAt) {
    static RoleResponse from(RoleEntity r) {
      return new RoleResponse(
          r.getId(),
          r.getApp().getId(),
          r.getCode(),
          r.getName(),
          r.getDescription(),
          r.isSystem(),
          r.getCreatedDate());
    }
  }
}
