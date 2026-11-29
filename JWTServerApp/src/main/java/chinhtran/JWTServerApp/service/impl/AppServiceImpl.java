package chinhtran.JWTServerApp.service.impl;

import static chinhtran.JWTServerApp.service.Guard.*;

import chinhtran.JWTServerApp.consts.MessageKeys;
import chinhtran.JWTServerApp.exceptions.BusinessException;
import chinhtran.JWTServerApp.repository.AppRepository;
import chinhtran.JWTServerApp.repository.UserAppRepository;
import chinhtran.JWTServerApp.repository.entity.AppEntity;
import chinhtran.JWTServerApp.service.AppService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AppServiceImpl implements AppService {

  private final AppRepository apps;
  private final UserAppRepository memberships;

  @Autowired
  public AppServiceImpl(AppRepository apps, UserAppRepository memberships) {
    this.apps = apps;
    this.memberships = memberships;
  }

  @Override
  @Transactional
  public AppEntity create(String code, String name, String description) {
    String c = requireCode(code, MessageKeys.Field.APP_CODE);
    String n = requireText(name, MessageKeys.Field.APP_NAME);
    if (apps.existsByCode(c)) {
      throw new BusinessException(MessageKeys.App.CODE_DUPLICATE, List.of(c));
    }
    AppEntity app = new AppEntity();
    app.setCode(c);
    app.setName(n);
    app.setDescription(description);
    app.setActive(true);
    return apps.save(app);
  }

  @Override
  @Transactional
  public AppEntity update(Long id, String name, String description) {
    String n = requireText(name, MessageKeys.Field.APP_NAME);
    AppEntity app = getOrThrow(id);
    app.setName(n);
    app.setDescription(description);
    return app; // flushed on commit (dirty checking)
  }

  @Override
  public AppEntity getById(Long id) {
    return getOrThrow(id);
  }

  @Override
  public AppEntity getByCode(String code) {
    String c = requireCode(code, MessageKeys.Field.APP_CODE);
    return apps.findByCode(c)
        .orElseThrow(() -> new BusinessException(MessageKeys.App.NOT_FOUND_BY_CODE, List.of(c)));
  }

  @Override
  public List<AppEntity> listAll() {
    return apps.findAllApps();
  }

  @Override
  public List<AppEntity> listActive() {
    return apps.findAllActive();
  }

  @Override
  public Page<AppEntity> listPage(Pageable pageable) {
    return apps.findPage(requireNotNull(pageable, MessageKeys.Field.PAGEABLE));
  }

  @Override
  public List<AppEntity> search(String keyword) {
    return apps.search(requireText(keyword, MessageKeys.Field.KEYWORD));
  }

  @Override
  @Transactional
  public AppEntity activate(Long id) {
    getOrThrow(id);
    apps.activate(id);
    return getOrThrow(id);
  }

  @Override
  @Transactional
  public AppEntity deactivate(Long id) {
    getOrThrow(id);
    if (isSystemApp(id)) {
      throw new BusinessException(
          MessageKeys.App.DEACTIVATE_SYSTEM, List.of(String.valueOf(AppEntity.SYSTEM_APP_ID)));
    }
    apps.deactivate(id);
    return getOrThrow(id);
  }

  @Override
  @Transactional
  public void delete(Long id) {
    getOrThrow(id);
    if (isSystemApp(id)) {
      throw new BusinessException(
          MessageKeys.App.DELETE_SYSTEM, List.of(String.valueOf(AppEntity.SYSTEM_APP_ID)));
    }
    long users = memberships.countByAppId(id);
    if (users > 0) {
      throw new BusinessException(MessageKeys.App.DELETE_HAS_USERS, List.of(String.valueOf(users)));
    }
    if (apps.deleteAppById(id) == 0) {
      throw new BusinessException(
          MessageKeys.Common.NOT_FOUND, List.of(MessageKeys.Entity.APP, String.valueOf(id)));
    }
  }

  // ---------------------------------------------------------------------

  private AppEntity getOrThrow(Long id) {
    requireNotNull(id, MessageKeys.Field.APP_ID);
    return apps.findById(id)
        .orElseThrow(
            () ->
                new BusinessException(
                    MessageKeys.Common.NOT_FOUND,
                    List.of(MessageKeys.Entity.APP, String.valueOf(id))));
  }

  private boolean isSystemApp(Long id) {
    return Long.valueOf(AppEntity.SYSTEM_APP_ID).equals(id);
  }
}
