-- Администратор для демонстрационного экзамена
-- Логин: Conf2027, пароль: Demo77
-- password_hash получен встроенным PasswordHasher из ASP.NET Core, поэтому
-- backend сможет проверить этот пароль при входе.
INSERT INTO users (login, password_hash, full_name, phone, email, role_id)
VALUES (
    'Conf2027',
    'AQAAAAIAAYagAAAAEHLandIQBuIc+QjON+CCEpwY2Ul379nezhc1mx0B6WP4osAOv1vuXjDcZ3F77/ol8w==',
    'Администратор',
    '8(000)000-00-00',
    'admin@conference.local',
    2
)
ON CONFLICT (login) DO NOTHING;
