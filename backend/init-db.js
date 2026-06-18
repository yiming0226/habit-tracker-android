// 一键建表：读取 schema.sql 在 kl_test 里执行。
// 用法：npm run init-db
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
import 'dotenv/config';
import mysql from 'mysql2/promise';

const __dirname = dirname(fileURLToPath(import.meta.url));

async function main() {
  const sql = readFileSync(join(__dirname, 'schema.sql'), 'utf8');
  const conn = await mysql.createConnection({
    host: process.env.DB_HOST || '127.0.0.1',
    port: Number(process.env.DB_PORT || 3306),
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || '',
    database: process.env.DB_NAME || 'kl_test',
    multipleStatements: true,
  });
  await conn.query(sql);
  await conn.end();
  console.log(`✅ 已在 ${process.env.DB_NAME || 'kl_test'} 建好 habit / check_in 表`);
}

main().catch((err) => {
  console.error('❌ 建表失败：', err.message);
  process.exit(1);
});
