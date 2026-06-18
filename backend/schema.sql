-- 在 kl_test 里建 Habit Ring 的两张表（加 _ym 后缀便于在共用库里区分）。
-- 与 Android 本地 Room 实体一一对应：
--   habit_ym    <- com.example.myapplication.data.local.entity.Habit
--   check_in_ym <- com.example.myapplication.data.local.entity.CheckIn
-- 服务端表的自增主键 id 充当 App 里的 serverId。
-- category 存分类 key（如 'studying'），emoji 由 App 端映射；颜色全 App 统一，不入库。

CREATE TABLE IF NOT EXISTS habit_ym (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    category    VARCHAR(32)  NOT NULL DEFAULT 'studying',
    note        TEXT,
    created_at  BIGINT       NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS check_in_ym (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    habit_id    BIGINT NOT NULL,
    epoch_day   BIGINT NOT NULL,
    created_at  BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_habit_day_ym (habit_id, epoch_day),
    CONSTRAINT fk_checkin_habit_ym FOREIGN KEY (habit_id)
        REFERENCES habit_ym (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
