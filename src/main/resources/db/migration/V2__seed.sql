-- Seed roles
INSERT INTO sys_role(role_code, role_name, description)
VALUES
  ('ADMIN', '관리자', '관리 기능 접근 가능'),
  ('USER',  '사용자', '일반 기능 접근')
ON CONFLICT (role_code) DO NOTHING;

-- Seed admin user (username=admin, password=admin1234)
INSERT INTO sys_user(username, password_hash, display_name, role_code, use_yn)
VALUES ('admin', '$2b$10$cqxmhC8s1w6NkPKEBMgYYuE1240t93CuRK4QCGuPtYgEMCk8jBsMy', '관리자', 'ADMIN', true)
ON CONFLICT (username) DO NOTHING;

-- Seed Admin menu tree (is_admin_menu=true)
-- Root: 관리자
INSERT INTO sys_menu(parent_menu_id, menu_name, path, icon, sort_order, use_yn, is_admin_menu)
VALUES (NULL, '관리자', NULL, 'shield', 0, true, true)
ON CONFLICT DO NOTHING;

-- Child menus under '관리자'
WITH root AS (
  SELECT menu_id FROM sys_menu WHERE menu_name='관리자' AND parent_menu_id IS NULL LIMIT 1
)
INSERT INTO sys_menu(parent_menu_id, menu_name, path, icon, sort_order, use_yn, is_admin_menu)
SELECT root.menu_id, x.menu_name, x.path, x.icon, x.sort_order, true, true
FROM root
JOIN (VALUES
  ('공통코드', '/admin/common-codes', 'list', 0),
  ('메뉴관리', '/admin/menus', 'menu', 1),
  ('게시판관리', '/admin/boards', 'layout', 2)
) AS x(menu_name, path, icon, sort_order) ON true
ON CONFLICT DO NOTHING;

-- Seed example common code group + codes
INSERT INTO cmn_code_group(group_code, group_name, description, use_yn, sort_order)
VALUES ('YN', '예/아니오', '공통 예/아니오', true, 0)
ON CONFLICT (group_code) DO NOTHING;

INSERT INTO cmn_code(group_code, code, value, use_yn, sort_order)
VALUES
  ('YN', 'Y', '예', true, 0),
  ('YN', 'N', '아니오', true, 1)
ON CONFLICT (group_code, code) DO NOTHING;
