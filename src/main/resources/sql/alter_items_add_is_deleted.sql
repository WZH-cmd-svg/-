-- 迁移：添加物品软删除支持
-- 日期: 2026-04-02
-- 说明: 将物理删除改为软删除，保留被收藏的物品记录

-- 1. 添加 is_deleted
ALTER TABLE items ADD COLUMN IF NOT EXISTS is_deleted INT DEFAULT 0 COMMENT '是否已删除（软删除）0-正常 1-已删除';

-- 2. 创建索引以提升查询性能
CREATE INDEX IF NOT EXISTS idx_is_deleted ON items(is_deleted);

-- 3. 确保所有现有物品的 is_deleted 值为 0
UPDATE items SET is_deleted = 0 WHERE is_deleted IS NULL;

-- 4. 注意事项：
--    - 删除物品时不再使用 DELETE FROM items，而是 UPDATE items SET is_deleted = 1, status = 'DELETED'
--    - 查询物品时需添加 is_deleted = 0 条件过滤已删除物品
--    - 收藏功能仍可查看已删除物品的快照，但标记为"已下架"
