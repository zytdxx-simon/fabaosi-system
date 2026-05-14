-- ============================================
-- 更新文件配置中的端口号：48080 -> 58080
-- 执行此脚本后，新上传的文件URL将使用正确的端口
-- ============================================

-- 更新本地存储配置的 domain
UPDATE infra_file_config 
SET config = REPLACE(config, 'http://127.0.0.1:48080', 'http://127.0.0.1:58080'),
    updater = 'admin',
    update_time = NOW()
WHERE config LIKE '%http://127.0.0.1:48080%';

-- 查看更新结果
SELECT id, name, storage, master, config 
FROM infra_file_config 
WHERE config LIKE '%domain%';

-- 注意：已上传的文件的URL（存储在infra_file表中）不会自动更新
-- 如果需要更新已有文件的URL，可以执行以下SQL（可选）：
-- UPDATE infra_file 
-- SET url = REPLACE(url, 'http://127.0.0.1:48080', 'http://127.0.0.1:58080')
-- WHERE url LIKE '%http://127.0.0.1:48080%';
