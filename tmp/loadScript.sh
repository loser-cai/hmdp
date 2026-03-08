# 1. 加载脚本并获取 SHA1
sha=$(redis-cli SCRIPT LOAD "$(cat /Users/a0000/work_space/utils/black-horse-review/dianping-backend/src/main/resources/lua/getMachineId.lua)")
# 返回：d3d19481798ea20c57c19c30404ca4ce43e0bbf4

# 2. 使用 EVALSHA 执行（注意格式）
redis-cli EVALSHA "$sha"   0 "192.168.1.100"
