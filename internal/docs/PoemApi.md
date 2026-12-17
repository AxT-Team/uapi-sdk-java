# PoemApi

All URIs are relative to *https://uapis.cn*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getSaying**](PoemApi.md#getSaying) | **GET** /saying | 一言 |
| [**getSayingDaily**](PoemApi.md#getSayingDaily) | **GET** /saying/daily | 每日一言 |
| [**getSayingList**](PoemApi.md#getSayingList) | **GET** /saying/list | 一言语料库目录 |
| [**getSayingMoment**](PoemApi.md#getSayingMoment) | **GET** /saying/moment | 按当前时段推荐一言 |
| [**getSayingRandom**](PoemApi.md#getSayingRandom) | **GET** /saying/random | 一言（随机/每日/场景/此刻） |
| [**getSayingRecommend**](PoemApi.md#getSayingRecommend) | **GET** /saying/recommend | 按场景推荐一言 |
| [**postSayingMatch**](PoemApi.md#postSayingMatch) | **POST** /saying/match | 按文本关键词匹配一言 |


<a id="getSaying"></a>
# **getSaying**
> GetSaying200Response getSaying()

一言

想在你的应用里每天展示一句不一样的话，给用户一点小小的惊喜吗？这个“一言”接口就是为此而生。  ## 功能概述 每次调用，它都会从我们精心收集的、包含数千条诗词、动漫台词、名人名言的语料库中，随机返回一条。你可以用它来做网站首页的Slogan、应用的启动语，或者任何需要灵感点缀的地方。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    try {
      GetSaying200Response result = apiInstance.getSaying();
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#getSaying");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**GetSaying200Response**](GetSaying200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 请求成功！返回一条随机的语录。 |  -  |
| **500** | 当语料库为空或无法读取时。 |  -  |

<a id="getSayingDaily"></a>
# **getSayingDaily**
> GetSayingDaily200Response getSayingDaily(source, category, tag)

每日一言

返回与当前日期及调用凭证绑定的确定性每日语料。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    String source = "source_example"; // String | 语料库来源过滤，支持逗号分隔多个值。
    String category = "category_example"; // String | 语料分类过滤，支持逗号分隔多个值。
    String tag = "tag_example"; // String | 语料标签过滤，支持逗号分隔多个值。
    try {
      GetSayingDaily200Response result = apiInstance.getSayingDaily(source, category, tag);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#getSayingDaily");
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
| **source** | **String**| 语料库来源过滤，支持逗号分隔多个值。 | [optional] |
| **category** | **String**| 语料分类过滤，支持逗号分隔多个值。 | [optional] |
| **tag** | **String**| 语料标签过滤，支持逗号分隔多个值。 | [optional] |

### Return type

[**GetSayingDaily200Response**](GetSayingDaily200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功返回每日语料 |  -  |

<a id="getSayingList"></a>
# **getSayingList**
> GetSayingList200Response getSayingList(source)

一言语料库目录

返回可用的语料库、分类与标签目录。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    String source = "source_example"; // String | 按语料库来源过滤，支持逗号分隔多个值。
    try {
      GetSayingList200Response result = apiInstance.getSayingList(source);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#getSayingList");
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
| **source** | **String**| 按语料库来源过滤，支持逗号分隔多个值。 | [optional] |

### Return type

[**GetSayingList200Response**](GetSayingList200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功返回语料库目录 |  -  |

<a id="getSayingMoment"></a>
# **getSayingMoment**
> GetSayingMoment200Response getSayingMoment(source, category, tag)

按当前时段推荐一言

根据当前时间段自动推荐贴合心境的语料。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    String source = "source_example"; // String | 语料库来源过滤，支持逗号分隔多个值。
    String category = "category_example"; // String | 语料分类过滤，支持逗号分隔多个值。
    String tag = "tag_example"; // String | 语料标签过滤，支持逗号分隔多个值。
    try {
      GetSayingMoment200Response result = apiInstance.getSayingMoment(source, category, tag);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#getSayingMoment");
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
| **source** | **String**| 语料库来源过滤，支持逗号分隔多个值。 | [optional] |
| **category** | **String**| 语料分类过滤，支持逗号分隔多个值。 | [optional] |
| **tag** | **String**| 语料标签过滤，支持逗号分隔多个值。 | [optional] |

### Return type

[**GetSayingMoment200Response**](GetSayingMoment200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功返回当前时段推荐语料 |  -  |

<a id="getSayingRandom"></a>
# **getSayingRandom**
> GetSayingRandom200Response getSayingRandom(mode, scene, source, category, tag)

一言（随机/每日/场景/此刻）

一言接口，返回一条随机语录。通过 &#x60;mode&#x60; 参数切换四种返回方式，并支持按来源、分类、标签过滤。  ## 四种模式（&#x60;mode&#x60;） - **&#x60;random&#x60;（默认）**：每次调用随机返回一条语录。 - **&#x60;daily&#x60;**：同一天内返回固定的同一条，适合每日打卡、签到等场景。 - **&#x60;recommend&#x60;**：配合 &#x60;scene&#x60; 参数，返回指定场景（如 &#x60;night&#x60;、&#x60;morning&#x60;）的语录。 - **&#x60;moment&#x60;**：根据请求时所处时段，自动返回应景语录。  ## 语言控制 语料分中英文两类，可通过 &#x60;source&#x60; 或 &#x60;category&#x60; 控制： - 需要中文：&#x60;source&#x60; 选「综合句子语料库 / 曹星宇句子集」，或 &#x60;category&#x60; 选中文分类（如 影视、文学、诗词）。 - 需要英文：&#x60;source&#x60; 选「Quotable / 英文历史名言」。  ## 使用须知 &gt; [!NOTE] &gt; - &#x60;source&#x60;、&#x60;category&#x60;、&#x60;tag&#x60; 支持多值，用英文逗号 &#x60;,&#x60; 或分号 &#x60;;&#x60; 分隔。 &gt; - &#x60;scene&#x60; 仅在 &#x60;mode&#x3D;recommend&#x60; 时生效且必填，其他模式下会被忽略。 &gt; - 请求示例： &gt;   - 随机：&#x60;GET /api/v1/saying/random&#x60; &gt;   - 每日：&#x60;GET /api/v1/saying/random?mode&#x3D;daily&#x60; &gt;   - 场景：&#x60;GET /api/v1/saying/random?mode&#x3D;recommend&amp;scene&#x3D;night&#x60; &gt;   - 此刻：&#x60;GET /api/v1/saying/random?mode&#x3D;moment&#x60;

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    String mode = "random"; // String | 运行模式。不传或 random 为随机一言；可选 daily、recommend、moment。
    String scene = "dawn"; // String | 推荐场景。当 mode=recommend 时必填，例如 night、morning、work 等。请从[支持的场景列表](#enum-list)中选择。
    String source = "caoxingyu sentence"; // String | 语料来源过滤。支持重复传参，或使用逗号/分号分隔多个值。请从[支持的来源列表](#enum-list)中选择。
    String category = "category_example"; // String | 分类过滤。支持重复传参，或使用逗号/分号分隔多个值。请从[支持的分类列表](#enum-list)中选择。
    String tag = "tag_example"; // String | 标签过滤。支持重复传参，或使用逗号/分号分隔多个值。请从[支持的标签列表](#enum-list)中选择。
    try {
      GetSayingRandom200Response result = apiInstance.getSayingRandom(mode, scene, source, category, tag);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#getSayingRandom");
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
| **mode** | **String**| 运行模式。不传或 random 为随机一言；可选 daily、recommend、moment。 | [optional] [default to random] [enum: random, daily, recommend, moment] |
| **scene** | **String**| 推荐场景。当 mode&#x3D;recommend 时必填，例如 night、morning、work 等。请从[支持的场景列表](#enum-list)中选择。 | [optional] [enum: dawn, morning, noon, afternoon, evening, night, deep-night, work, coding, meeting, relax, emo, philosophy] |
| **source** | **String**| 语料来源过滤。支持重复传参，或使用逗号/分号分隔多个值。请从[支持的来源列表](#enum-list)中选择。 | [optional] [enum: caoxingyu sentence, english historical quotes, quotable, sentences bundle] |
| **category** | **String**| 分类过滤。支持重复传参，或使用逗号/分号分隔多个值。请从[支持的分类列表](#enum-list)中选择。 | [optional] |
| **tag** | **String**| 标签过滤。支持重复传参，或使用逗号/分号分隔多个值。请从[支持的标签列表](#enum-list)中选择。 | [optional] |

### Return type

[**GetSayingRandom200Response**](GetSayingRandom200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 请求成功。&#x60;random&#x60; 模式直接返回语录对象；&#x60;daily&#x60; / &#x60;recommend&#x60; / &#x60;moment&#x60; 模式返回带模式信息的包装对象，语录本体在 &#x60;item&#x60; 字段中。 |  -  |
| **400** | 参数无效。通常是由于指定的推荐场景不存在，或者过滤参数格式有误。 |  -  |
| **404** | 未找到满足当前过滤条件的语录数据。 |  -  |

<a id="getSayingRecommend"></a>
# **getSayingRecommend**
> GetSayingRecommend200Response getSayingRecommend(scene, source, category, tag)

按场景推荐一言

根据传入的场景参数（scene）推荐匹配的语料。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    String scene = "scene_example"; // String | 推荐场景标识。
    String source = "source_example"; // String | 语料库来源过滤，支持逗号分隔多个值。
    String category = "category_example"; // String | 语料分类过滤，支持逗号分隔多个值。
    String tag = "tag_example"; // String | 语料标签过滤，支持逗号分隔多个值。
    try {
      GetSayingRecommend200Response result = apiInstance.getSayingRecommend(scene, source, category, tag);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#getSayingRecommend");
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
| **scene** | **String**| 推荐场景标识。 | [optional] |
| **source** | **String**| 语料库来源过滤，支持逗号分隔多个值。 | [optional] |
| **category** | **String**| 语料分类过滤，支持逗号分隔多个值。 | [optional] |
| **tag** | **String**| 语料标签过滤，支持逗号分隔多个值。 | [optional] |

### Return type

[**GetSayingRecommend200Response**](GetSayingRecommend200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功返回场景推荐语料 |  -  |

<a id="postSayingMatch"></a>
# **postSayingMatch**
> PostSayingMatch200Response postSayingMatch(postSayingMatchRequest)

按文本关键词匹配一言

按输入文本对语料库进行关键词匹配评分并返回最相关的语料列表。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PoemApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    PoemApi apiInstance = new PoemApi(defaultClient);
    PostSayingMatchRequest postSayingMatchRequest = new PostSayingMatchRequest(); // PostSayingMatchRequest | 
    try {
      PostSayingMatch200Response result = apiInstance.postSayingMatch(postSayingMatchRequest);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PoemApi#postSayingMatch");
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
| **postSayingMatchRequest** | [**PostSayingMatchRequest**](PostSayingMatchRequest.md)|  | |

### Return type

[**PostSayingMatch200Response**](PostSayingMatch200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功返回匹配结果 |  -  |

