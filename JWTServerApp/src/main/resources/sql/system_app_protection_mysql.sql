-- =====================================================================
-- Last line of defence for the system app (apps.id = 1), MySQL 8
--   * apps row 1 cannot be deleted or deactivated
--   * memberships in app 1 cannot be SUSPENDED
-- Run after app_role_schema_mysql.sql
-- =====================================================================
USE restaurant_db;

DROP TRIGGER IF EXISTS trg_apps_protect_delete;
DROP TRIGGER IF EXISTS trg_apps_protect_update;
DROP TRIGGER IF EXISTS trg_user_apps_protect_insert;
DROP TRIGGER IF EXISTS trg_user_apps_protect_update;

DELIMITER $$

CREATE TRIGGER trg_apps_protect_delete BEFORE DELETE ON apps
FOR EACH ROW
BEGIN
    IF OLD.id = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'System app (id 1) cannot be deleted';
    END IF;
END$$

CREATE TRIGGER trg_apps_protect_update BEFORE UPDATE ON apps
FOR EACH ROW
BEGIN
    IF OLD.id = 1 AND (NEW.active = 0 OR NEW.id <> 1) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'System app (id 1) cannot be deactivated or re-keyed';
    END IF;
END$$

CREATE TRIGGER trg_user_apps_protect_insert BEFORE INSERT ON user_apps
FOR EACH ROW
BEGIN
    IF NEW.app_id = 1 AND NEW.status = 'SUSPENDED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Membership in the system app (id 1) cannot be SUSPENDED';
    END IF;
END$$

CREATE TRIGGER trg_user_apps_protect_update BEFORE UPDATE ON user_apps
FOR EACH ROW
BEGIN
    IF NEW.app_id = 1 AND NEW.status = 'SUSPENDED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Membership in the system app (id 1) cannot be SUSPENDED';
    END IF;
END$$

DELIMITER ;
