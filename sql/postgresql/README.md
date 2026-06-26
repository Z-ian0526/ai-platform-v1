# PostgreSQL 初始化脚本

执行顺序：

1. 执行 `ruoyi_system.sql`，创建 RuoYi 系统表、代码生成表和基础种子数据。
2. 执行 `quartz.sql`，创建 Quartz JDBC 表。
3. 执行 `00_extensions.sql`，在数据库实例已安装 PostGIS 时自动启用扩展；未安装时仅输出 notice。
4. 执行 `01_mining_schema.sql`，创建平台 `mining_*` 业务表。
5. 执行 `02_mining_seed.sql`，写入三类固定场景、业务字典和菜单权限。

原始 `sql/ry_20260417.sql` 与 `sql/quartz.sql` 保持为上游 MySQL 脚本，仅用于对照，不直接用于 PostgreSQL。
