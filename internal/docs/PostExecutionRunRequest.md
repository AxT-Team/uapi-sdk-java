

# PostExecutionRunRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**code** | **String** | 完整的源代码内容。最大 65536 字节。 |  |
|**language** | [**LanguageEnum**](#LanguageEnum) | 编程语言及其推荐标识符。 |  |
|**network** | [**PostExecutionRunRequestNetwork**](PostExecutionRunRequestNetwork.md) |  |  [optional] |
|**packs** | **List&lt;String&gt;** | 请求加载的第三方库运行包。可选值：python-libs、node-libs（JavaScript/TypeScript 共用）、go-libs、c-libs、cpp-libs。各包包含的库请见[支持的库列表](#enum-list)。不需要时传空数组 [] 或不传。 |  [optional] |
|**stdin** | **String** | 传递给程序的标准输入流内容。最大 65536 字节。 |  [optional] |
|**timeoutMs** | **Integer** | 用户程序的执行超时时间（毫秒）。范围 1 - 30000。 |  [optional] |



## Enum: LanguageEnum

| Name | Value |
|---- | -----|
| PYTHON | &quot;python&quot; |
| JAVASCRIPT | &quot;javascript&quot; |
| TYPESCRIPT | &quot;typescript&quot; |
| GO | &quot;go&quot; |
| C | &quot;c&quot; |
| CPP | &quot;cpp&quot; |



