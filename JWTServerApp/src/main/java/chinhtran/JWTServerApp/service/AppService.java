package chinhtran.JWTServerApp.service;

import chinhtran.JWTServerApp.repository.entity.AppEntity;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Manages apps. App id 1 is the system app: it can never be deactivated or deleted. */
public interface AppService {

  /** The code is normalised to upper case and cannot be changed later. */
  AppEntity create(String code, String name, String description);

  AppEntity update(Long id, String name, String description);

  AppEntity getById(Long id);

  AppEntity getByCode(String code);

  List<AppEntity> listAll();

  List<AppEntity> listActive();

  Page<AppEntity> listPage(Pageable pageable);

  List<AppEntity> search(String keyword);

  AppEntity activate(Long id);

  /**
   * @throws com.restaurant.exception.BusinessException for the system app (id 1)
   */
  AppEntity deactivate(Long id);

  /**
   * Deletes the app together with its roles (database cascade).
   *
   * @throws com.restaurant.exception.BusinessException for the system app (id 1) or while users
   *     still have access
   */
  void delete(Long id);
}
