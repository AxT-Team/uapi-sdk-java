

# GetSayingRandom200Response


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**author** | **String** | 作者或说话者。 |  [optional] |
|**authorinfo** | [**GetSayingRandom200ResponseOneOfAuthorinfo**](GetSayingRandom200ResponseOneOfAuthorinfo.md) |  |  [optional] |
|**category** | **String** | 语录分类。 |  [optional] |
|**content** | **String** | 语录正文。 |  [optional] |
|**contentLength** | **Integer** | 正文字数。 |  [optional] |
|**corpus** | **String** | 所属语料库标识。 |  [optional] |
|**createdAt** | **String** | 语料入库时间戳（秒），部分语料返回。 |  [optional] |
|**matchedTags** | **List&lt;String&gt;** | 命中的标签，部分模式返回。 |  [optional] |
|**source** | **String** | 语录出处或来源。 |  [optional] |
|**uuid** | **String** | 语录唯一标识。 |  [optional] |
|**currentTime** | **String** | 仅 moment 模式返回，服务器当前时间，ISO 8601 格式。 |  [optional] |
|**date** | **String** | 仅 daily 模式返回，对应日期，格式 YYYY-MM-DD。 |  [optional] |
|**item** | [**GetSayingRandom200ResponseOneOf1Item**](GetSayingRandom200ResponseOneOf1Item.md) |  |  [optional] |
|**mode** | **String** | 当前运行模式。 |  [optional] |
|**scene** | [**GetSayingRandom200ResponseOneOf1Scene**](GetSayingRandom200ResponseOneOf1Scene.md) |  |  [optional] |
|**seed** | **String** | 当次结果的确定性种子。 |  [optional] |
|**timeSegment** | **String** | 仅 moment 模式返回，命中的时段标识。 |  [optional] |



