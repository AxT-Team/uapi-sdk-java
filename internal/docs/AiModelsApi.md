# AiModelsApi

All URIs are relative to *https://uapis.cn*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getAiModels**](AiModelsApi.md#getAiModels) | **GET** /ai/models | 查询 AI 模型列表 |


<a id="getAiModels"></a>
# **getAiModels**
> GetAiModels200Response getAiModels(q, provider, type, modality, capability, sort, order, page, limit)

查询 AI 模型列表

想要在你的 AI 应用里做一个动态的“模型选择器”？或者想对比一下市面上各类大模型的参数和计费价格？这个接口帮你一网打尽全网主流的 AI 模型信息。  ## 功能概述 调用此接口，即可获取全网主流 AI 模型的详细名录。不仅包含模型的 ID、名称和所属厂商，还详细标注了该模型支持的输入/输出模态（文本、图像、文件等）以及进阶能力（如深度推理 Reasoning、工具调用 Tools）。  **多维度的筛选与排序** 你可以通过参数对庞大的模型库进行精准过滤。例如，只筛选 &#x60;deepseek&#x60; 厂商的模型，或者只看支持 &#x60;image&#x60; 视觉模态的模型；同时还支持按模型发布时间或上下文窗口大小进行排序。  **分页与数量控制** 如果需要完整拉取，可以直接将 &#x60;limit&#x60; 设为 &#x60;0&#x60;（默认值）。若仅作展示测试，推荐设定合理的 &#x60;limit&#x60; 数值。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.AiModelsApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    AiModelsApi apiInstance = new AiModelsApi(defaultClient);
    String q = "q_example"; // String | 全局模糊搜索关键词，支持匹配模型 ID、名称、厂商或模型描述。
    String provider = "openai"; // String | 按模型所属厂商过滤。支持逗号分隔多选，例如 `deepseek,openai`。查看[全部支持厂商](#enum-list)。
    String type = "language"; // String | 按模型的基础用途类型过滤。
    String modality = "text"; // String | 按模型支持的模态过滤。只要模型的输入或输出支持该模态即算命中。
    String capability = "reasoning"; // String | 按模型支持的进阶功能能力过滤。
    String sort = "released_at"; // String | 排序字段。不传则使用系统默认排序。
    String order = "asc"; // String | 排序方向。
    Integer page = 1; // Integer | 当前请求的页码。默认为 1。
    Integer limit = 0; // Integer | 单次返回的最大数量。范围 0 - 5000。默认值为 0，表示不做分页限制，直接返回全部。
    try {
      GetAiModels200Response result = apiInstance.getAiModels(q, provider, type, modality, capability, sort, order, page, limit);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling AiModelsApi#getAiModels");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **q** | **String**| 全局模糊搜索关键词，支持匹配模型 ID、名称、厂商或模型描述。 | [optional] |
| **provider** | **String**| 按模型所属厂商过滤。支持逗号分隔多选，例如 &#x60;deepseek,openai&#x60;。查看[全部支持厂商](#enum-list)。 | [optional] [enum: openai, anthropic, google, deepseek, meta, mistral, xai, alibaba, tencent, baidu, bytedance, zhipu, minimax, moonshot] |
| **type** | **String**| 按模型的基础用途类型过滤。 | [optional] [enum: language, embedding, reranking, image, video, speech, transcription, ocr] |
| **modality** | **String**| 按模型支持的模态过滤。只要模型的输入或输出支持该模态即算命中。 | [optional] [enum: text, image, audio, video, file, pdf] |
| **capability** | **String**| 按模型支持的进阶功能能力过滤。 | [optional] [enum: reasoning, tools, structured_output, web_search, long_context] |
| **sort** | **String**| 排序字段。不传则使用系统默认排序。 | [optional] [enum: released_at, name, provider, context_window] |
| **order** | **String**| 排序方向。 | [optional] [enum: asc, desc] |
| **page** | **Integer**| 当前请求的页码。默认为 1。 | [optional] [default to 1] |
| **limit** | **Integer**| 单次返回的最大数量。范围 0 - 5000。默认值为 0，表示不做分页限制，直接返回全部。 | [optional] [default to 0] |

### Return type

[**GetAiModels200Response**](GetAiModels200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 查询成功，返回符合条件的模型列表及分页元数据。 |  -  |
| **400** | 查询参数不合法。例如给定的 limit 超出范围，或传入了不支持的模态/排序类型。 |  -  |
| **502** | 模型目录服务暂时不可用，请稍后重试。 |  -  |
| **504** | 模型目录加载超时，系统在处理海量模型数据时耗时过长，请稍后重试。 |  -  |

