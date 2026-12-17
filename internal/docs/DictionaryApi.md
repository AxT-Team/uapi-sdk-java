# DictionaryApi

All URIs are relative to *https://uapis.cn*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getDictionaryAudio**](DictionaryApi.md#getDictionaryAudio) | **GET** /dictionary/audio | 单词发音 |
| [**getDictionaryLookup**](DictionaryApi.md#getDictionaryLookup) | **GET** /dictionary/lookup | 单词查询 |
| [**getDictionarySuggest**](DictionaryApi.md#getDictionarySuggest) | **GET** /dictionary/suggest | 词典推荐语 |


<a id="getDictionaryAudio"></a>
# **getDictionaryAudio**
> File getDictionaryAudio(word, accent)

单词发音

光看音标不知道怎么读？用这个接口为单词配上纯正的真人发音，并且支持英式与美式两种口音自由切换。  ## 功能概述 只需传入单词文本和所需的口音类型，接口就会直接响应 &#x60;.mp3&#x60; 格式的二进制音频流。你可以直接把接口地址塞进前端的 &#x60;&lt;audio&gt;&#x60; 标签里播放，或者将其下载保存为本地音频文件。另外，“单词查询”接口中返回的 &#x60;audio&#x60; 字段，实际上也就是直接拼装好的本接口地址。  ## 使用须知 &gt; [!NOTE] &gt; 本接口成功调用时返回的是 &#x60;audio/mpeg&#x60; 格式的二进制音频流，而不是常规的 JSON。如果在代码里使用 Fetch 或 Axios 调用并处理返回数据，请务必以 &#x60;blob&#x60; 或 &#x60;arraybuffer&#x60; 的形式接收响应内容。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.DictionaryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    DictionaryApi apiInstance = new DictionaryApi(defaultClient);
    String word = "present"; // String | 要发音的英文单词，长度不超过 64 个字符。
    String accent = "uk"; // String | 口音偏好：uk（英式）或 us（美式），默认 uk。
    try {
      File result = apiInstance.getDictionaryAudio(word, accent);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling DictionaryApi#getDictionaryAudio");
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
| **word** | **String**| 要发音的英文单词，长度不超过 64 个字符。 | |
| **accent** | **String**| 口音偏好：uk（英式）或 us（美式），默认 uk。 | [optional] [default to uk] [enum: uk, us] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: audio/mpeg, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 请求成功，响应体为 MP3 格式的二进制音频数据。 |  -  |
| **400** | 参数错误。例如 word 参数为空或 accent 指定了不支持的口音。 |  -  |
| **404** | 未找到该单词的音频文件。 |  -  |
| **502** | 发音服务暂时不可用，请稍后重试。 |  -  |

<a id="getDictionaryLookup"></a>
# **getDictionaryLookup**
> GetDictionaryLookup200Response getDictionaryLookup(word, lang, engine)

单词查询

想在自己的背单词应用、阅读插件或聊天机器人里加个查词功能？输入一个英文单词，就能立刻拿到一本详尽的“微型词典”。  ## 功能概述 传入你要查询的英文单词，接口会返回一整份全方位的词条数据。数据结构是高度动态的——如果某个单词没有常见词组或近义词，对应的字段会自动省略，方便前端精简渲染。  ## 返回内容涵盖 - **音标与发音** (&#x60;phonetics&#x60;)：包含英式（UK）与美式（US）音标，以及可直接在前端播放的发音音频链接。 - **中文释义** (&#x60;definitions&#x60;)：按词性归类的中文翻译。 - **英英释义** (&#x60;english_definitions&#x60;)：英文原汁原味的解释及附带的短例句。 - **词形变化** (&#x60;word_forms&#x60;)：复数、过去式、比较级等形态转换。 - **词组与近义词** (&#x60;phrases&#x60; / &#x60;synonyms&#x60;)：常见的搭配词组，以及按词性归类的近义词。 - **双语例句** (&#x60;examples&#x60;)：真实语境下的中英双语例句。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.DictionaryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    DictionaryApi apiInstance = new DictionaryApi(defaultClient);
    String word = "present"; // String | 要查询的英文单词，长度不超过 64 个字符。
    String lang = "en"; // String | 目标语种。目前仅支持 en（默认）。
    String engine = "local"; // String | 查询引擎。设为 local 时走高速模式，延迟更低；不传则使用默认查询方式。
    try {
      GetDictionaryLookup200Response result = apiInstance.getDictionaryLookup(word, lang, engine);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling DictionaryApi#getDictionaryLookup");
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
| **word** | **String**| 要查询的英文单词，长度不超过 64 个字符。 | |
| **lang** | **String**| 目标语种。目前仅支持 en（默认）。 | [optional] [default to en] [enum: en] |
| **engine** | **String**| 查询引擎。设为 local 时走高速模式，延迟更低；不传则使用默认查询方式。 | [optional] [enum: local] |

### Return type

[**GetDictionaryLookup200Response**](GetDictionaryLookup200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 查询成功，返回该单词的完整词条数据。 |  -  |
| **400** | 参数错误。例如 word 参数为空或超过了最大长度限制。 |  -  |
| **404** | 未找到该单词的释义，可能是由于拼写错误或词库暂未收录。 |  -  |
| **502** | 查词服务暂时不可用，请稍后重试。 |  -  |

<a id="getDictionarySuggest"></a>
# **getDictionarySuggest**
> GetDictionarySuggest200Response getDictionarySuggest(q, limit)

词典推荐语

想在查词框里加上“边输入边联想”的丝滑体验？用户刚敲下几个字母，就能立刻看到相关的候选词，这就是这个接口的拿手好戏。  ## 功能概述 传入用户正在输入的前缀 &#x60;q&#x60;（也兼容参数名 &#x60;word&#x60;），接口会快速返回一组匹配的候选单词，并附带简短的中文释义。用户选中某个词后，你可以再拿它去调用[单词查询](/docs/api-reference/get-dictionary-lookup)接口获取完整的词条详情。  ## 返回内容涵盖 - **query**：本次实际参与匹配的查询前缀。 - **count**：返回的候选词数量。 - **suggestions**：推荐列表数组。每项包含 &#x60;word&#x60;（候选词）和可选的 &#x60;meaning&#x60;（简短释义）。  ## 使用须知 **空结果处理** 当输入的前缀没有匹配到任何单词时，接口会正常返回 HTTP 200，并且 &#x60;suggestions&#x60; 会是一个空数组 &#x60;[]&#x60;。在前端对接时，直接将候选列表置空即可，无需将其当做异常错误来处理。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.DictionaryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    DictionaryApi apiInstance = new DictionaryApi(defaultClient);
    String q = "pre"; // String | 要联想的英文前缀，长度不超过 64 个字符（也支持使用参数名 word）。
    Integer limit = 10; // Integer | 最多返回多少条候选词。默认 10，最大 30。
    try {
      GetDictionarySuggest200Response result = apiInstance.getDictionarySuggest(q, limit);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling DictionaryApi#getDictionarySuggest");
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
| **q** | **String**| 要联想的英文前缀，长度不超过 64 个字符（也支持使用参数名 word）。 | |
| **limit** | **Integer**| 最多返回多少条候选词。默认 10，最大 30。 | [optional] [default to 10] |

### Return type

[**GetDictionarySuggest200Response**](GetDictionarySuggest200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 查询成功，返回单词推荐列表。如果没有匹配项，suggestions 将为空数组。 |  -  |
| **400** | 参数错误。例如 q 参数为空、长度超限，或 limit 不在合法范围内。 |  -  |
| **502** | 服务暂时不可用，请稍后重试。 |  -  |

