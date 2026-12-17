

# PostSensitiveWordAnalyzeRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**keyword** | **String** | 要分析的单个关键词。最长 1,000 字符。 |  [optional] |
|**keywords** | **List&lt;String&gt;** | 待分析的关键词列表（兼容批量模式，单条最多 1000 字符，整次请求合计最多 20000 字符；若同时传入 keyword 则优先使用 keyword）。 |  [optional] |



