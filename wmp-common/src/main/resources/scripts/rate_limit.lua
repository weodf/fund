-- 获取参数
local key = KEYS[1]
local amount = tonumber(ARGV[1])
local expireSeconds = tonumber(ARGV[2])

-- 获取当前累计金额
local currentAmount = redis.call('get', key)
if currentAmount then
    currentAmount = tonumber(currentAmount)
    -- 检查是否超过限额
    if currentAmount + amount > 500000 then
        return 0
    end
    -- 更新累计金额
    redis.call('set', key, currentAmount + amount)
    return 1
else
    -- 如果key不存在，创建新的记录
    redis.call('set', key, amount)
    redis.call('expire', key, expireSeconds)
    return 1
end