

# GetSayingRandom200ResponseOneOf1

包装对象。外层字段随 mode 不同而不同，语录本体统一放在 item 中。

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**currentTime** | **String** | 仅 moment 模式返回，服务器当前时间，ISO 8601 格式。 |  [optional] |
|**date** | **String** | 仅 daily 模式返回，对应日期，格式 YYYY-MM-DD。 |  [optional] |
|**item** | [**GetSayingRandom200ResponseOneOf1Item**](GetSayingRandom200ResponseOneOf1Item.md) |  |  [optional] |
|**mode** | **String** | 当前运行模式。 |  [optional] |
|**scene** | [**GetSayingRandom200ResponseOneOf1Scene**](GetSayingRandom200ResponseOneOf1Scene.md) |  |  [optional] |
|**seed** | **String** | 当次结果的确定性种子。 |  [optional] |
|**timeSegment** | **String** | 仅 moment 模式返回，命中的时段标识。 |  [optional] |



