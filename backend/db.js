// MySQL 连接池（连 kl_test）。Builder 模式：createPool 用配置对象构造。
import 'dotenv/config';
import mysql from 'mysql2/promise';

export const pool = mysql.createPool({
  host: process.env.DB_HOST || '127.0.0.1',
  port: Number(process.env.DB_PORT || 3306),
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || '',
  database: process.env.DB_NAME || 'kl_test',
  waitForConnections: true,
  connectionLimit: 10,
  charset: 'utf8mb4',
  // 远程 RDS 跨区延迟高（~435ms RTT，握手偶发飙到十几秒），默认 10s 连接超时会触发 ETIMEDOUT。
  connectTimeout: 30000,
  // 开 TCP keep-alive，防止空闲连接被 RDS/防火墙静默断开（重用时报 ECONNRESET / packets out of order）。
  enableKeepAlive: true,
  keepAliveInitialDelay: 10000,
  // 主动回收空闲连接，避免拿到已被服务端关掉的死连接。
  maxIdle: 5,
  idleTimeout: 60000,
});
