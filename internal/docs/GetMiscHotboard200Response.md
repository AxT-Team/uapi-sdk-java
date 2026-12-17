

# GetMiscHotboard200Response


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**_list** | [**List&lt;GetMiscHotboard200ResponseOneOfListInner&gt;**](GetMiscHotboard200ResponseOneOfListInner.md) | 热榜条目列表。 |  [optional] |
|**snapshotTime** | **Integer** | 时光机模式返回的快照实际时间戳（毫秒）。当前热榜模式下通常不返回。 |  [optional] |
|**type** | **String** |  |  [optional] |
|**updateTime** | **String** | 热榜更新时间，UTC 时间（ISO 8601 格式，以 Z 结尾）。时光机模式下对应返回快照的更新时间。 |  [optional] |
|**count** | **Integer** | 匹配到的结果数量。 |  [optional] |
|**keyword** | **String** | 搜索关键词。 |  [optional] |
|**results** | [**List&lt;GetMiscHotboard200ResponseOneOf1ResultsInner&gt;**](GetMiscHotboard200ResponseOneOf1ResultsInner.md) | 搜索结果数组。 |  [optional] |



