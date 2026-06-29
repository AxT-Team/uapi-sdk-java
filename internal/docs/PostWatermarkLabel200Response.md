

# PostWatermarkLabel200Response


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**applied** | **List&lt;String&gt;** | 本次实际注入成功的标识层级，可能包含 &#39;watermark&#39;、&#39;explicit&#39;、&#39;metadata&#39;。 |  [optional] |
|**capacityChars** | **Integer** | 当前配置下的隐形水印最大容量（若开启）。 |  [optional] |
|**contentProducer** | **String** | 成功写入的服务提供者编码。 |  [optional] |
|**format** | **String** | 实际输出的图片格式。 |  [optional] |
|**imageBase64** | **String** | 处理完成后的图片 Base64 编码。 |  [optional] |
|**imageName** | **String** | 原始图片文件名（若请求中包含则返回）。 |  [optional] |
|**watermarkPayload** | **String** | 成功嵌入的隐形水印内容（若开启）。 |  [optional] |



