// Habit Ring 后端：给 Android App 提供 REST 接口，数据落在 kl_test。
// 接口与 App 的 HabitApi.kt 严格对齐：
//   GET    /api/habits
//   POST   /api/habits
//   PUT    /api/habits/:id
//   DELETE /api/habits/:id
//   PUT    /api/habits/:id/checkins/:day
//   DELETE /api/habits/:id/checkins/:day
import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import { pool } from './db.js';

// kl_test 是共用库，表名加 _ym 后缀便于区分。改这里即可统一切换表名。
const HABIT = 'habit_ym';
const CHECKIN = 'check_in_ym';

const app = express();
app.use(cors());
app.use(express.json());

// 可选鉴权：API_TOKEN 非空时，校验 Authorization: Bearer <token>
const API_TOKEN = process.env.API_TOKEN || '';
app.use((req, res, next) => {
  if (!API_TOKEN) return next();
  const auth = req.header('Authorization') || '';
  if (auth === `Bearer ${API_TOKEN}`) return next();
  return res.status(401).json({ error: 'unauthorized' });
});

// 把一行 habit + 其打卡天数组装成 App 需要的 DTO
function toDto(row, checkedDays) {
  return {
    id: String(row.id),
    name: row.name,
    category: row.category,
    note: row.note || '',
    checkedDays,
  };
}

async function loadHabitDto(id) {
  const [habits] = await pool.query(`SELECT * FROM ${HABIT} WHERE id = ?`, [id]);
  if (habits.length === 0) return null;
  const [days] = await pool.query(
    `SELECT epoch_day FROM ${CHECKIN} WHERE habit_id = ? ORDER BY epoch_day`,
    [id]
  );
  return toDto(habits[0], days.map((d) => Number(d.epoch_day)));
}

// 把 DTO 里的 checkedDays 同步成数据库现状（多删少补）
async function reconcileCheckIns(conn, habitId, checkedDays) {
  const [rows] = await conn.query(
    `SELECT epoch_day FROM ${CHECKIN} WHERE habit_id = ?`,
    [habitId]
  );
  const local = new Set(rows.map((r) => Number(r.epoch_day)));
  const remote = new Set((checkedDays || []).map(Number));
  const now = Date.now();
  for (const day of remote) {
    if (!local.has(day)) {
      await conn.query(
        `INSERT IGNORE INTO ${CHECKIN} (habit_id, epoch_day, created_at) VALUES (?, ?, ?)`,
        [habitId, day, now]
      );
    }
  }
  for (const day of local) {
    if (!remote.has(day)) {
      await conn.query(
        `DELETE FROM ${CHECKIN} WHERE habit_id = ? AND epoch_day = ?`,
        [habitId, day]
      );
    }
  }
}

// 健康检查
app.get('/api/health', async (_req, res) => {
  try {
    await pool.query('SELECT 1');
    res.json({ ok: true });
  } catch (err) {
    res.status(500).json({ ok: false, error: err.message });
  }
});

// 列出全部习惯（含打卡天数）
app.get('/api/habits', async (_req, res, next) => {
  try {
    const [habits] = await pool.query(`SELECT * FROM ${HABIT} ORDER BY created_at DESC`);
    const [allDays] = await pool.query(`SELECT habit_id, epoch_day FROM ${CHECKIN}`);
    const byHabit = new Map();
    for (const d of allDays) {
      const list = byHabit.get(d.habit_id) || [];
      list.push(Number(d.epoch_day));
      byHabit.set(d.habit_id, list);
    }
    res.json(habits.map((h) => toDto(h, byHabit.get(h.id) || [])));
  } catch (err) {
    next(err);
  }
});

// 新建习惯
app.post('/api/habits', async (req, res, next) => {
  const conn = await pool.getConnection();
  try {
    const { name, category, note, checkedDays } = req.body;
    if (!name) return res.status(400).json({ error: 'name is required' });
    await conn.beginTransaction();
    const [result] = await conn.query(
      `INSERT INTO ${HABIT} (name, category, note, created_at) VALUES (?, ?, ?, ?)`,
      [name, category || 'studying', note || '', Date.now()]
    );
    const newId = result.insertId;
    await reconcileCheckIns(conn, newId, checkedDays);
    await conn.commit();
    res.status(201).json(await loadHabitDto(newId));
  } catch (err) {
    await conn.rollback();
    next(err);
  } finally {
    conn.release();
  }
});

// 更新习惯
app.put('/api/habits/:id', async (req, res, next) => {
  const conn = await pool.getConnection();
  try {
    const { id } = req.params;
    const { name, category, note, checkedDays } = req.body;
    await conn.beginTransaction();
    const [result] = await conn.query(
      `UPDATE ${HABIT} SET name = ?, category = ?, note = ? WHERE id = ?`,
      [name, category || 'studying', note || '', id]
    );
    if (result.affectedRows === 0) {
      await conn.rollback();
      return res.status(404).json({ error: 'habit not found' });
    }
    if (checkedDays !== undefined) await reconcileCheckIns(conn, id, checkedDays);
    await conn.commit();
    res.json(await loadHabitDto(id));
  } catch (err) {
    await conn.rollback();
    next(err);
  } finally {
    conn.release();
  }
});

// 删除习惯（外键级联删打卡）
app.delete('/api/habits/:id', async (req, res, next) => {
  try {
    await pool.query(`DELETE FROM ${HABIT} WHERE id = ?`, [req.params.id]);
    res.status(204).end();
  } catch (err) {
    next(err);
  }
});

// 某天打卡
app.put('/api/habits/:id/checkins/:day', async (req, res, next) => {
  try {
    const { id, day } = req.params;
    await pool.query(
      `INSERT IGNORE INTO ${CHECKIN} (habit_id, epoch_day, created_at) VALUES (?, ?, ?)`,
      [id, day, Date.now()]
    );
    res.status(204).end();
  } catch (err) {
    next(err);
  }
});

// 取消某天打卡
app.delete('/api/habits/:id/checkins/:day', async (req, res, next) => {
  try {
    const { id, day } = req.params;
    await pool.query(`DELETE FROM ${CHECKIN} WHERE habit_id = ? AND epoch_day = ?`, [id, day]);
    res.status(204).end();
  } catch (err) {
    next(err);
  }
});

// 统一错误处理
app.use((err, _req, res, _next) => {
  console.error(err);
  res.status(500).json({ error: err.message });
});

const PORT = Number(process.env.PORT || 8080);
app.listen(PORT, () => {
  console.log(`🚀 Habit backend 运行在 http://localhost:${PORT}  (DB: ${process.env.DB_NAME || 'kl_test'})`);
});
