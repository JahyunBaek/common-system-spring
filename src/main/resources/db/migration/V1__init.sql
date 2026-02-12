-- =========================================================
-- Common System schema (PostgreSQL)
-- =========================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1) Roles
CREATE TABLE IF NOT EXISTS sys_role (
  role_code        varchar(20) PRIMARY KEY,
  role_name        varchar(50) NOT NULL,
  description      text,
  created_at       timestamptz NOT NULL DEFAULT now(),
  updated_at       timestamptz NOT NULL DEFAULT now()
);

-- 2) Users
CREATE TABLE IF NOT EXISTS sys_user (
  user_id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  username         varchar(50) NOT NULL UNIQUE,
  password_hash    varchar(200) NOT NULL,
  display_name     varchar(100) NOT NULL,
  email            varchar(255),
  role_code        varchar(20) NOT NULL REFERENCES sys_role(role_code),
  use_yn           boolean NOT NULL DEFAULT true,
  last_login_at    timestamptz,
  created_at       timestamptz NOT NULL DEFAULT now(),
  updated_at       timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_sys_user_role ON sys_user(role_code);

-- 3) Refresh Token (hash only)
CREATE TABLE IF NOT EXISTS auth_refresh_token (
  token_id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id                 bigint NOT NULL REFERENCES sys_user(user_id),
  token_hash              char(64) NOT NULL UNIQUE,
  issued_at               timestamptz NOT NULL DEFAULT now(),
  expires_at              timestamptz NOT NULL,
  revoked_at              timestamptz,
  replaced_by_token_hash  char(64),
  user_agent              text,
  ip                      inet,
  created_at              timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_refresh_user_expires ON auth_refresh_token(user_id, expires_at);
CREATE INDEX IF NOT EXISTS idx_refresh_expires ON auth_refresh_token(expires_at);

-- 4) Common Code
CREATE TABLE IF NOT EXISTS cmn_code_group (
  group_code      varchar(50) PRIMARY KEY,
  group_name      varchar(100) NOT NULL,
  description     text,
  use_yn          boolean NOT NULL DEFAULT true,
  sort_order      int NOT NULL DEFAULT 0,
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS cmn_code (
  group_code      varchar(50) NOT NULL REFERENCES cmn_code_group(group_code) ON DELETE CASCADE,
  code            varchar(50) NOT NULL,
  value           varchar(200) NOT NULL,
  use_yn          boolean NOT NULL DEFAULT true,
  sort_order      int NOT NULL DEFAULT 0,
  description     text,
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (group_code, code)
);

CREATE INDEX IF NOT EXISTS idx_cmn_code_group_sort ON cmn_code(group_code, sort_order);

-- 5) Menu Tree
CREATE TABLE IF NOT EXISTS sys_menu (
  menu_id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  parent_menu_id  bigint REFERENCES sys_menu(menu_id),
  menu_name       varchar(100) NOT NULL,
  path            varchar(255),
  icon            varchar(50),
  sort_order      int NOT NULL DEFAULT 0,
  use_yn          boolean NOT NULL DEFAULT true,
  is_admin_menu   boolean NOT NULL DEFAULT false,
  created_by      bigint REFERENCES sys_user(user_id),
  updated_by      bigint REFERENCES sys_user(user_id),
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_sys_menu_path ON sys_menu(path) WHERE path IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_sys_menu_parent_sort ON sys_menu(parent_menu_id, sort_order);

-- 6) Board
CREATE TABLE IF NOT EXISTS bbs_board (
  board_id        bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  board_code      varchar(50) NOT NULL UNIQUE,
  board_name      varchar(100) NOT NULL,
  description     text,
  menu_id         bigint UNIQUE REFERENCES sys_menu(menu_id),
  use_yn          boolean NOT NULL DEFAULT true,
  created_by      bigint REFERENCES sys_user(user_id),
  updated_by      bigint REFERENCES sys_user(user_id),
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now()
);

-- 7) Post
CREATE TABLE IF NOT EXISTS bbs_post (
  post_id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  board_id        bigint NOT NULL REFERENCES bbs_board(board_id),
  title           varchar(200) NOT NULL,
  content         text NOT NULL,
  view_count      int NOT NULL DEFAULT 0,
  is_notice       boolean NOT NULL DEFAULT false,
  deleted_yn      boolean NOT NULL DEFAULT false,
  deleted_at      timestamptz,
  created_by      bigint REFERENCES sys_user(user_id),
  updated_by      bigint REFERENCES sys_user(user_id),
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bbs_post_board_created ON bbs_post(board_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_bbs_post_deleted ON bbs_post(deleted_yn);

-- 8) Comment
CREATE TABLE IF NOT EXISTS bbs_comment (
  comment_id        bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  post_id           bigint NOT NULL REFERENCES bbs_post(post_id) ON DELETE CASCADE,
  parent_comment_id bigint REFERENCES bbs_comment(comment_id) ON DELETE SET NULL,
  content           text NOT NULL,
  deleted_yn        boolean NOT NULL DEFAULT false,
  deleted_at        timestamptz,
  created_by        bigint REFERENCES sys_user(user_id),
  updated_by        bigint REFERENCES sys_user(user_id),
  created_at        timestamptz NOT NULL DEFAULT now(),
  updated_at        timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_bbs_comment_post_created ON bbs_comment(post_id, created_at ASC);

-- 9) Audit log (optional)
CREATE TABLE IF NOT EXISTS sys_audit_log (
  audit_id        bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  actor_user_id   bigint REFERENCES sys_user(user_id),
  action          varchar(50) NOT NULL,
  target_type     varchar(50) NOT NULL,
  target_id       varchar(100),
  before_json     jsonb,
  after_json      jsonb,
  ip              inet,
  user_agent      text,
  created_at      timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_audit_created ON sys_audit_log(created_at DESC);

-- 10) updated_at trigger
CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_sys_user_updated_at') THEN
    CREATE TRIGGER trg_sys_user_updated_at
    BEFORE UPDATE ON sys_user
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_cmn_code_group_updated_at') THEN
    CREATE TRIGGER trg_cmn_code_group_updated_at
    BEFORE UPDATE ON cmn_code_group
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_cmn_code_updated_at') THEN
    CREATE TRIGGER trg_cmn_code_updated_at
    BEFORE UPDATE ON cmn_code
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_sys_menu_updated_at') THEN
    CREATE TRIGGER trg_sys_menu_updated_at
    BEFORE UPDATE ON sys_menu
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_bbs_board_updated_at') THEN
    CREATE TRIGGER trg_bbs_board_updated_at
    BEFORE UPDATE ON bbs_board
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_bbs_post_updated_at') THEN
    CREATE TRIGGER trg_bbs_post_updated_at
    BEFORE UPDATE ON bbs_post
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_bbs_comment_updated_at') THEN
    CREATE TRIGGER trg_bbs_comment_updated_at
    BEFORE UPDATE ON bbs_comment
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
  END IF;
END$$;
