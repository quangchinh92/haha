package chinhtran.JWTServerApp.controller.app;

import chinhtran.JWTServerApp.repository.entity.AppEntity;
import chinhtran.JWTServerApp.service.AppService;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * App management. App id 1 is the system app: it cannot be deactivated or deleted (the service
 * answers with a business-rule error). Entities are never returned directly; request/response
 * records are nested below.
 */
@RestController
@RequestMapping("/api/apps")
public class AppController {

  private final AppService appService;

  @Autowired
  public AppController(AppService appService) {
    this.appService = appService;
  }

  @PostMapping
  public ResponseEntity<AppResponse> create(@RequestBody CreateAppRequest request) {
    AppEntity app = appService.create(request.code(), request.name(), request.description());
    return ResponseEntity.created(URI.create("/api/apps/" + app.getId()))
        .body(AppResponse.from(app));
  }

  @GetMapping("/{id}")
  public AppResponse getById(@PathVariable("id") Long id) {
    return AppResponse.from(appService.getById(id));
  }

  @GetMapping("/code/{code}")
  public AppResponse getByCode(@PathVariable("code") String code) {
    return AppResponse.from(appService.getByCode(code));
  }

  /** keyword (code or name) wins over activeOnly; without filters all apps are returned. */
  @GetMapping
  public List<AppResponse> list(
      @RequestParam(value = "keyword", required = false) String keyword,
      @RequestParam(value = "activeOnly", defaultValue = "false") boolean activeOnly) {
    List<AppEntity> result;
    if (keyword != null && !keyword.isBlank()) {
      result = appService.search(keyword);
    } else if (activeOnly) {
      result = appService.listActive();
    } else {
      result = appService.listAll();
    }
    return result.stream().map(AppResponse::from).toList();
  }

  /** Zero-based page; size is clamped to 1..100. */
  @GetMapping("/page")
  public PageResponse<AppResponse> page(
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    Page<AppEntity> result =
        appService.listPage(
            PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("id")));
    return new PageResponse<>(
        result.getContent().stream().map(AppResponse::from).toList(),
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages());
  }

  /** The code cannot be changed. */
  @PutMapping("/{id}")
  public AppResponse update(@PathVariable("id") Long id, @RequestBody UpdateAppRequest request) {
    return AppResponse.from(appService.update(id, request.name(), request.description()));
  }

  @PostMapping("/{id}/activate")
  public AppResponse activate(@PathVariable("id") Long id) {
    return AppResponse.from(appService.activate(id));
  }

  /** Refused for the system app (id 1). */
  @PostMapping("/{id}/deactivate")
  public AppResponse deactivate(@PathVariable("id") Long id) {
    return AppResponse.from(appService.deactivate(id));
  }

  /** Refused for the system app (id 1) and while users still have access. */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("id") Long id) {
    appService.delete(id);
  }

  // ================================================================== DTOs

  public record CreateAppRequest(String code, String name, String description) {}

  public record UpdateAppRequest(String name, String description) {}

  public record AppResponse(
      Long id,
      String code,
      String name,
      String description,
      boolean active,
      boolean systemApp,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    static AppResponse from(AppEntity a) {
      return new AppResponse(
          a.getId(),
          a.getCode(),
          a.getName(),
          a.getDescription(),
          a.isActive(),
          a.isSystemApp(),
          a.getCreatedDate(),
          a.getUpdatedDate());
    }
  }

  public record PageResponse<T>(
      List<T> items, int page, int size, long totalElements, int totalPages) {}
}
