-- =====================================================================
-- Multi-user / multi-app access model - MySQL 8.0.16+
-- ASSUMPTION: your existing table is `users` with primary key `id BIGINT`.
-- Adjust the foreign key in user_apps if your table/column names differ.
-- =====================================================================
USE restaurant_db;

CREATE TABLE apps (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)  NULL ON UPDATE CURRENT_TIMESTAMP(6),

    code        VARCHAR(50)  NOT NULL,
    name        VARCHAR(150) NOT NULL,
    description VARCHAR(500) NULL,
    active      TINYINT(1)   NOT NULL DEFAULT 1,
    aes_key     VARCHAR(255) NOT NULL,   -- Base64 AES-256 key of this app

    PRIMARY KEY (id),
    CONSTRAINT uk_apps_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)  NULL ON UPDATE CURRENT_TIMESTAMP(6),

    app_id      BIGINT       NOT NULL,
    code        VARCHAR(50)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    is_system   TINYINT(1)   NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_roles_app_code UNIQUE (app_id, code),
    CONSTRAINT fk_roles_app FOREIGN KEY (app_id) REFERENCES apps (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_apps (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6) NULL ON UPDATE CURRENT_TIMESTAMP(6),

    user_id     BIGINT      NOT NULL,
    app_id      BIGINT      NOT NULL,
    status      VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    granted_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),
    CONSTRAINT uk_user_apps_user_app UNIQUE (user_id, app_id),
    KEY idx_user_apps_user (user_id),
    KEY idx_user_apps_app (app_id),
    CONSTRAINT fk_user_apps_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_apps_app  FOREIGN KEY (app_id)  REFERENCES apps (id)  ON DELETE CASCADE,
    CONSTRAINT chk_user_apps_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Join table of @ManyToMany UserApp.roles
CREATE TABLE user_app_roles (
    user_app_id BIGINT NOT NULL,
    role_id     BIGINT NOT NULL,

    PRIMARY KEY (user_app_id, role_id),
    KEY idx_user_app_roles_role (role_id),
    CONSTRAINT fk_uar_user_app FOREIGN KEY (user_app_id) REFERENCES user_apps (id) ON DELETE CASCADE,
    CONSTRAINT fk_uar_role     FOREIGN KEY (role_id)     REFERENCES roles (id)     ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Example data
-- The FIRST row gets id 1 = the system app (cannot be deleted or deactivated).
INSERT INTO apps (code, name, description, aes_key) VALUES
 ('ADMIN_PORTAL', 'Admin Portal', 'System app: back-office for restaurant managers', TO_BASE64(RANDOM_BYTES(32))),
 ('BOOKING_WEB',  'Booking Website', 'Public booking site', TO_BASE64(RANDOM_BYTES(32)));

INSERT INTO roles (app_id, code, name, is_system)
SELECT id, 'ADMIN', 'Administrator', 1 FROM apps WHERE code = 'ADMIN_PORTAL'
UNION ALL SELECT id, 'MANAGER', 'Manager', 1 FROM apps WHERE code = 'ADMIN_PORTAL'
UNION ALL SELECT id, 'STAFF', 'Staff', 1 FROM apps WHERE code = 'ADMIN_PORTAL'
UNION ALL SELECT id, 'CUSTOMER', 'Customer', 1 FROM apps WHERE code = 'BOOKING_WEB';
