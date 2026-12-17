

# PostImageMatting200Response


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**format** | **String** | 实际响应的图片格式。 |  [optional] |
|**height** | **Integer** | 结果图片的实际高度（像素）。 |  [optional] |
|**imageBase64** | **String** | 处理后的结果图片 Base64 字符串（不含 Data URI 前缀，可直接渲染或保存）。 |  [optional] |
|**imageName** | **String** | 结果图片文件名。仅当请求中传入了 image_name 或上传了 file 时才会返回。 |  [optional] |
|**mattingMs** | **BigDecimal** | 图像抠图推理的耗时，单位毫秒。 |  [optional] |
|**model** | **String** | 本次推理实际命中的分割模型。 |  [optional] |
|**output** | **String** | 实际使用的输出模式。 |  [optional] |
|**width** | **Integer** | 结果图片的实际宽度（像素）。 |  [optional] |



