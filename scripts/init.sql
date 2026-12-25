CREATE TABLE app_user (
    login VARCHAR PRIMARY KEY,
    salt_hex VARCHAR(32) NOT NULL CHECK (REGEXP_LIKE(salt_hex, '^[0-9a-f]{32}$')),
    password_hash_hex VARCHAR(64) NOT NULL CHECK (REGEXP_LIKE(password_hash_hex, '^[0-9a-f]{64}$'))
);

CREATE TABLE access_resource (
    resource_path VARCHAR PRIMARY KEY,
    parent_path VARCHAR REFERENCES access_resource(resource_path),
    max_volume INTEGER NOT NULL CHECK (max_volume >= 0),
    CHECK (
        (parent_path IS NULL AND REGEXP_LIKE(resource_path, '^[A-Za-z0-9_]{1,20}$'))
        OR
        (parent_path IS NOT NULL
         AND LEFT(resource_path, CHAR_LENGTH(parent_path) + 1) = parent_path || '.'
         AND REGEXP_LIKE(SUBSTRING(resource_path, CHAR_LENGTH(parent_path) + 2), '^[A-Za-z0-9_]{1,20}$'))
    )
);

CREATE TABLE resource_permission (
    resource_path VARCHAR NOT NULL REFERENCES access_resource(resource_path),
    user_login VARCHAR NOT NULL REFERENCES app_user(login),
    action_name VARCHAR(7) NOT NULL CHECK (action_name IN ('READ', 'WRITE', 'EXECUTE')),
    PRIMARY KEY (resource_path, user_login, action_name)
);

SET AUTOCOMMIT FALSE;

-- Учебные записи. Хранятся соль и хеш, совместимые с проверкой пароля из ЛР №5.
INSERT INTO app_user (login, salt_hex, password_hash_hex) VALUES
    ('alice', '0e740332beb40ed594df3f8ebf83504b', 'e6712a38e30b47ee8bedb6bf41776e5b5bd96466ddc19bf06a7af1535d2c0897'),
    ('bob', '4ade528fdc86873753aa442576396c2a', 'fab1a323232ef328b49c05bd9a8173cf8602c0ff366b1c6289d92688cd2884bc'),
    ('carol', 'fa2fda06d88abbd80c6bf9f2d7482068', '102d7f40262fa6221cfa22d961ca96a09244053f029831e47167bb3799d4eb8a');

INSERT INTO access_resource (resource_path, parent_path, max_volume) VALUES
    ('A', NULL, 100),
    ('D', NULL, 200);

INSERT INTO access_resource (resource_path, parent_path, max_volume) VALUES
    ('A.B', 'A', 50),
    ('D.E', 'D', 20);

INSERT INTO access_resource (resource_path, parent_path, max_volume) VALUES
    ('A.B.C', 'A.B', 10);

INSERT INTO resource_permission (resource_path, user_login, action_name) VALUES
    ('A', 'alice', 'READ'),
    ('A', 'alice', 'WRITE'),
    ('A', 'bob', 'READ'),
    ('A.B', 'alice', 'EXECUTE'),
    ('D', 'carol', 'READ'),
    ('D', 'carol', 'WRITE'),
    ('D', 'carol', 'EXECUTE');

COMMIT;
