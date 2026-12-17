# ImageApi

All URIs are relative to *https://uapis.cn*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getAvatarGravatar**](ImageApi.md#getAvatarGravatar) | **GET** /avatar/gravatar | 获取Gravatar头像 |
| [**getImageBingDaily**](ImageApi.md#getImageBingDaily) | **GET** /image/bing-daily | 获取必应每日壁纸 |
| [**getImageBingDailyHistory**](ImageApi.md#getImageBingDailyHistory) | **GET** /image/bing-daily/history | 查询必应壁纸历史 |
| [**getImageMotou**](ImageApi.md#getImageMotou) | **GET** /image/motou | 生成摸摸头GIF (QQ号) |
| [**getImageQrcode**](ImageApi.md#getImageQrcode) | **GET** /image/qrcode | 生成二维码 |
| [**getImageTobase64**](ImageApi.md#getImageTobase64) | **GET** /image/tobase64 | 图片转 Base64 |
| [**postImageCompress**](ImageApi.md#postImageCompress) | **POST** /image/compress | 无损压缩图片 |
| [**postImageDecode**](ImageApi.md#postImageDecode) | **POST** /image/decode | 解码并缩放图片 |
| [**postImageFrombase64**](ImageApi.md#postImageFrombase64) | **POST** /image/frombase64 | 通过Base64编码上传图片 |
| [**postImageMatting**](ImageApi.md#postImageMatting) | **POST** /image/matting | 图片抠图（背景移除） |
| [**postImageMotou**](ImageApi.md#postImageMotou) | **POST** /image/motou | 生成摸摸头GIF |
| [**postImageNsfw**](ImageApi.md#postImageNsfw) | **POST** /image/nsfw | 图片敏感检测 |
| [**postImageOcr**](ImageApi.md#postImageOcr) | **POST** /image/ocr | 通用 OCR 文字识别 |
| [**postImageSpeechless**](ImageApi.md#postImageSpeechless) | **POST** /image/speechless | 生成你们怎么不说话了表情包 |
| [**postImageSvg**](ImageApi.md#postImageSvg) | **POST** /image/svg | SVG转图片 |


<a id="getAvatarGravatar"></a>
# **getAvatarGravatar**
> File getAvatarGravatar(email, hash, s, d, r)

获取Gravatar头像

提供稳定、易用的头像获取能力，适合在网页或应用中直接展示头像。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String email = "shuakami@sdjz.wiki"; // String | 用户的 Email 地址。如果未提供 `hash` 参数，则此参数为必需。
    String hash = "hash_example"; // String | 用户 Email 地址的小写 MD5 哈希值。如果提供此参数，将忽略 `email` 参数。
    Integer s = 80; // Integer | 头像的尺寸，单位为像素。有效范围是 1 到 2048。
    String d = "mp"; // String | 当用户没有自己的 Gravatar 头像时，显示的默认头像类型。可选值包括 `mp`, `identicon`, `monsterid`, `wavatar`, `retro`, `robohash`, `blank`, `404`。
    String r = "g"; // String | 头像分级。可选值：`g`, `pg`, `r`, `x`。
    try {
      File result = apiInstance.getAvatarGravatar(email, hash, s, d, r);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#getAvatarGravatar");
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
| **email** | **String**| 用户的 Email 地址。如果未提供 &#x60;hash&#x60; 参数，则此参数为必需。 | [optional] |
| **hash** | **String**| 用户 Email 地址的小写 MD5 哈希值。如果提供此参数，将忽略 &#x60;email&#x60; 参数。 | [optional] |
| **s** | **Integer**| 头像的尺寸，单位为像素。有效范围是 1 到 2048。 | [optional] [default to 80] |
| **d** | **String**| 当用户没有自己的 Gravatar 头像时，显示的默认头像类型。可选值包括 &#x60;mp&#x60;, &#x60;identicon&#x60;, &#x60;monsterid&#x60;, &#x60;wavatar&#x60;, &#x60;retro&#x60;, &#x60;robohash&#x60;, &#x60;blank&#x60;, &#x60;404&#x60;。 | [optional] [default to mp] |
| **r** | **String**| 头像分级。可选值：&#x60;g&#x60;, &#x60;pg&#x60;, &#x60;r&#x60;, &#x60;x&#x60;。 | [optional] [default to g] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: image/*, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功响应，返回图片二进制数据。 |  * Content-Type -  <br>  * ETag -  <br>  * Cache-Control -  <br>  |
| **400** | 当请求中既没有提供 &#x60;email&#x60; 也没有提供 &#x60;hash&#x60; 参数时。 |  -  |
| **404** | 当 &#x60;d&#x3D;404&#x60; 且请求的 email 或 hash 没有对应的 Gravatar 头像时。 |  -  |

<a id="getImageBingDaily"></a>
# **getImageBingDaily**
> File getImageBingDaily(date, random, resolution, market, format)

获取必应每日壁纸

这个接口可以获取最新或指定日期的必应壁纸。默认直接返回图片，也可以传 &#x60;format&#x3D;json&#x60; 获取元数据，或者传 &#x60;format&#x3D;redirect&#x60; 直接跳转到最终图片地址。  ## 功能概述 - 不传参数时，默认返回当天壁纸图片二进制 - 可以传 &#x60;date&#x60; 查询指定日期的壁纸 - 可以传 &#x60;resolution&#x60; 选择 &#x60;4k&#x60; 或 &#x60;1080&#x60; - 可以传 &#x60;format&#x60; 控制返回图片、JSON 或 302 跳转 - 当传 &#x60;format&#x3D;json&#x60; 时，返回的是扁平 JSON 对象，里面会包含标题、副标题、说明文案、版权信息、问答信息和图片地址等字段  ## 参数说明 &#x60;resolution&#x60; 默认是 &#x60;4k&#x60;。 &#x60;format&#x60; 默认是 &#x60;image&#x60;。  &gt; 💡 小贴士：壁纸每日随必应更新，接口设有约 30 分钟缓存，当日新壁纸可能略有延迟，稍后重试即可。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String date = "date_example"; // String | 壁纸日期，格式是 `YYYY-MM-DD`。不传时返回当天壁纸。
    Boolean random = false; // Boolean | 是否每次请求随机返回一张历史壁纸。传 `true` 时生效；不能和 `date` 同时使用。不传或传 `false` 时保持默认当天/指定日期逻辑。
    String resolution = "4k"; // String | 返回图片的目标分辨率。可以传 `4k` 或 `1080`，不传时默认是 `4k`。
    String market = "zh-CN"; // String | 壁纸地区。不传时默认 `zh-CN`。传其他地区时返回该地区当天或指定日期的壁纸，只能查询最近 8 天，不能和 `random` 同时使用；副标题、说明文案和问答信息可能为空。
    String format = "image"; // String | 响应格式。可以传 `image`、`json` 或 `redirect`。不传时默认是 `image`。
    try {
      File result = apiInstance.getImageBingDaily(date, random, resolution, market, format);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#getImageBingDaily");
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
| **date** | **String**| 壁纸日期，格式是 &#x60;YYYY-MM-DD&#x60;。不传时返回当天壁纸。 | [optional] |
| **random** | **Boolean**| 是否每次请求随机返回一张历史壁纸。传 &#x60;true&#x60; 时生效；不能和 &#x60;date&#x60; 同时使用。不传或传 &#x60;false&#x60; 时保持默认当天/指定日期逻辑。 | [optional] [default to false] |
| **resolution** | **String**| 返回图片的目标分辨率。可以传 &#x60;4k&#x60; 或 &#x60;1080&#x60;，不传时默认是 &#x60;4k&#x60;。 | [optional] [default to 4k] [enum: 4k, 1080] |
| **market** | **String**| 壁纸地区。不传时默认 &#x60;zh-CN&#x60;。传其他地区时返回该地区当天或指定日期的壁纸，只能查询最近 8 天，不能和 &#x60;random&#x60; 同时使用；副标题、说明文案和问答信息可能为空。 | [optional] [default to zh-CN] [enum: zh-CN, en-US, ja-JP, en-GB, de-DE, en-CA, en-IN, fr-FR, fr-CA, it-IT, es-ES, pt-BR] |
| **format** | **String**| 响应格式。可以传 &#x60;image&#x60;、&#x60;json&#x60; 或 &#x60;redirect&#x60;。不传时默认是 &#x60;image&#x60;。 | [optional] [default to image] [enum: image, json, redirect] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: image/webp, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 请求成功。&#x60;format&#x3D;image&#x60; 返回图片二进制，&#x60;format&#x3D;json&#x60; 返回壁纸元数据。 |  -  |
| **302** | 当 &#x60;format&#x3D;redirect&#x60; 时，这个接口会通过 &#x60;Location&#x60; 响应头跳转到最终图片地址。 |  * Location -  <br>  |
| **400** | 请求参数不正确。 |  -  |
| **404** | 指定日期没有找到对应的壁纸。 |  -  |
| **500** | 服务器处理失败，请稍后重试。 |  -  |

<a id="getImageBingDailyHistory"></a>
# **getImageBingDailyHistory**
> GetImageBingDailyHistory200Response getImageBingDailyHistory(date, resolution, page, pageSize)

查询必应壁纸历史

这个接口用于查询必应壁纸历史列表，也可以按日期精确查询某一天。默认按时间倒序返回 JSON。  ## 功能概述 - 可以传 &#x60;date&#x60; 精确查询某一天，命中后只返回 1 条数据 - 不传 &#x60;date&#x60; 时，按时间倒序分页返回历史列表 - 可以传 &#x60;resolution&#x60; 让 &#x60;image_url&#x60; 直接对应 &#x60;4k&#x60; 或 &#x60;1080&#x60; - 可以传 &#x60;page&#x60; 和 &#x60;page_size&#x60; 控制分页 - 每条记录都是扁平 JSON 对象，里面会包含标题、副标题、说明文案、版权信息、问答信息和图片地址等字段  ## 参数说明 &#x60;resolution&#x60; 默认是 &#x60;4k&#x60;。 &#x60;page&#x60; 默认是 &#x60;1&#x60;，&#x60;page_size&#x60; 默认是 &#x60;30&#x60;，最大是 &#x60;100&#x60;。 当传了 &#x60;date&#x60; 以后，&#x60;page&#x60; 和 &#x60;page_size&#x60; 不生效。  &gt; 💡 小贴士：壁纸每日随必应更新，接口设有约 30 分钟缓存，当日新壁纸可能略有延迟，稍后重试即可。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String date = "2026-04-05"; // String | 壁纸日期，格式是 `YYYY-MM-DD`。传了以后会按日期精确查询，并且忽略 `page` 和 `page_size`。
    String resolution = "4k"; // String | 返回图片的目标分辨率。可以传 `4k` 或 `1080`，不传时默认是 `4k`。
    Integer page = 1; // Integer | 分页页码，必须是正整数。不传时默认是 `1`。只有在不传 `date` 时才生效。
    Integer pageSize = 30; // Integer | 每页条数，必须是正整数。不传时默认是 `30`，最大是 `100`。只有在不传 `date` 时才生效。
    try {
      GetImageBingDailyHistory200Response result = apiInstance.getImageBingDailyHistory(date, resolution, page, pageSize);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#getImageBingDailyHistory");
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
| **date** | **String**| 壁纸日期，格式是 &#x60;YYYY-MM-DD&#x60;。传了以后会按日期精确查询，并且忽略 &#x60;page&#x60; 和 &#x60;page_size&#x60;。 | [optional] |
| **resolution** | **String**| 返回图片的目标分辨率。可以传 &#x60;4k&#x60; 或 &#x60;1080&#x60;，不传时默认是 &#x60;4k&#x60;。 | [optional] [default to 4k] [enum: 4k, 1080] |
| **page** | **Integer**| 分页页码，必须是正整数。不传时默认是 &#x60;1&#x60;。只有在不传 &#x60;date&#x60; 时才生效。 | [optional] [default to 1] |
| **pageSize** | **Integer**| 每页条数，必须是正整数。不传时默认是 &#x60;30&#x60;，最大是 &#x60;100&#x60;。只有在不传 &#x60;date&#x60; 时才生效。 | [optional] [default to 30] |

### Return type

[**GetImageBingDailyHistory200Response**](GetImageBingDailyHistory200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 查询成功，返回历史壁纸列表和分页信息。 |  -  |
| **400** | 请求参数不正确。 |  -  |
| **404** | 按日期精确查询时，没有找到对应的壁纸。 |  -  |
| **500** | 服务器处理失败，请稍后重试。 |  -  |

<a id="getImageMotou"></a>
# **getImageMotou**
> File getImageMotou(qq, bgColor)

生成摸摸头GIF (QQ号)

想在线rua一下好友的头像吗？这个趣味接口可以满足你。  ## 功能概述 此接口通过GET方法，专门用于通过QQ号生成摸摸头GIF。你只需要提供一个QQ号码，我们就会自动获取其公开头像，并制作成一个可爱的动图。  ## 使用须知 - **响应格式**：接口成功时直接返回 &#x60;image/gif&#x60; 格式的二进制数据。 - **背景颜色**：你可以通过 &#x60;bg_color&#x60; 参数来控制GIF的背景。使用 &#x60;transparent&#x60; 选项可以让它更好地融入各种聊天背景中。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String qq = "10001"; // String | 你想要摸头的对象的QQ号码。
    String bgColor = "white"; // String | GIF的背景颜色。留空则由后端服务决定默认值。
    try {
      File result = apiInstance.getImageMotou(qq, bgColor);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#getImageMotou");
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
| **qq** | **String**| 你想要摸头的对象的QQ号码。 | |
| **bgColor** | **String**| GIF的背景颜色。留空则由后端服务决定默认值。 | [optional] [enum: white, black, transparent] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: image/gif, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 生成成功！响应体是GIF格式的图片二进制数据。 |  -  |
| **400** | 请求参数错误。必须提供有效的 &#39;qq&#39; 参数。 |  -  |
| **500** | 服务器内部错误。可能的原因包括：获取QQ头像失败，或在生成GIF过程中发生错误。 |  -  |

<a id="getImageQrcode"></a>
# **getImageQrcode**
> File getImageQrcode(text, size, format, transparent, fgcolor, bgcolor)

生成二维码

无论是网址、文本还是联系方式，通通可以变成一个二维码！这是一个非常灵活的二维码生成工具。  ## 功能概述 你提供一段文本内容，我们为你生成对应的二维码图片。你可以自定义尺寸、前景色、背景色，还支持透明背景，并选择不同的返回格式以适应不同场景。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String text = "https://www.bilibili.com/video/BV1uT4y1P7CX/"; // String | 你希望编码到二维码中的任何文本内容，比如一个URL、一段话或者一个JSON字符串。
    Integer size = 256; // Integer | 二维码图片的边长（正方形），单位是像素。有效范围是 256 到 2048 之间。
    String format = "image"; // String | 指定响应内容的格式。可选值为 `image`, `json`, `json_url`。
    Boolean transparent = false; // Boolean | 是否使用透明背景。启用后生成的 PNG 图片将具有 alpha 通道，背景透明。
    String fgcolor = "#000000"; // String | 二维码前景色（即二维码本身的颜色），使用十六进制格式。URL 中需要将 `#` 编码为 `%23`。
    String bgcolor = "#FFFFFF"; // String | 二维码背景色，使用十六进制格式。当 `transparent=true` 时此参数会被忽略。URL 中需要将 `#` 编码为 `%23`。
    try {
      File result = apiInstance.getImageQrcode(text, size, format, transparent, fgcolor, bgcolor);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#getImageQrcode");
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
| **text** | **String**| 你希望编码到二维码中的任何文本内容，比如一个URL、一段话或者一个JSON字符串。 | |
| **size** | **Integer**| 二维码图片的边长（正方形），单位是像素。有效范围是 256 到 2048 之间。 | [optional] [default to 256] |
| **format** | **String**| 指定响应内容的格式。可选值为 &#x60;image&#x60;, &#x60;json&#x60;, &#x60;json_url&#x60;。 | [optional] [default to image] [enum: image, json, json_url] |
| **transparent** | **Boolean**| 是否使用透明背景。启用后生成的 PNG 图片将具有 alpha 通道，背景透明。 | [optional] [default to false] |
| **fgcolor** | **String**| 二维码前景色（即二维码本身的颜色），使用十六进制格式。URL 中需要将 &#x60;#&#x60; 编码为 &#x60;%23&#x60;。 | [optional] [default to #000000] |
| **bgcolor** | **String**| 二维码背景色，使用十六进制格式。当 &#x60;transparent&#x3D;true&#x60; 时此参数会被忽略。URL 中需要将 &#x60;#&#x60; 编码为 &#x60;%23&#x60;。 | [optional] [default to #FFFFFF] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: image/png, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 请求成功。响应的格式和内容取决于你传入的 &#x60;format&#x60; 参数。请参考下面不同格式的定义。 |  -  |
| **400** | 请求参数错误。请检查 &#x60;text&#x60; 是否提供，&#x60;size&#x60; 是否在有效范围内，&#x60;format&#x60; 是否为支持的值。 |  -  |
| **500** | 服务器内部错误。在生成二维码的过程中发生了未知错误。 |  -  |

<a id="getImageTobase64"></a>
# **getImageTobase64**
> GetImageTobase64200Response getImageTobase64(url)

图片转 Base64

看到一张网上的图片，想把它转换成 Base64 编码以便嵌入到你的 HTML 或 CSS 中？用这个接口就对了。  ## 功能概述 你提供一个公开可访问的图片 URL，我们帮你把它下载下来，并转换成包含 MIME 类型的 Base64 Data URI 字符串返回给你。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String url = "https://ts3.tc.mm.bing.net/th?id=ORMS.44196851bb1757ec3f66572811fe8e07&pid=Wdp&w=612&h=304&qlt=90&c=1&rs=1&dpr=1.25&p=0"; // String | 需要转换为Base64的、可公开访问的图片URL地址。
    try {
      GetImageTobase64200Response result = apiInstance.getImageTobase64(url);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#getImageTobase64");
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
| **url** | **String**| 需要转换为Base64的、可公开访问的图片URL地址。 | |

### Return type

[**GetImageTobase64200Response**](GetImageTobase64200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 转换成功！返回包含Base64编码的JSON对象。 |  -  |
| **400** | 请求参数错误。请检查你是否提供了 &#x60;url&#x60; 参数，以及它是否是一个合法的URL格式。 |  -  |
| **502** | 获取图片失败。我们无法从你提供的URL下载图片。请检查该URL是否可以公开访问，以及它是否指向一个有效的图片资源。 |  -  |

<a id="postImageCompress"></a>
# **postImageCompress**
> File postImageCompress(_file, level, format)

无损压缩图片

还在为图片体积和加载速度发愁吗？体验一下我们强大的**无损压缩服务**，它能在几乎不牺牲任何肉眼可感知的画质的前提下，将图片体积压缩到极致。  ## 功能概述 你只需要上传一张常见的图片（如 PNG, JPG），选择一个压缩等级，就能获得一个体积小到惊人的压缩文件。这对于需要大量展示高清图片的网站、App 或小程序来说，是优化用户体验、节省带宽和存储成本的利器。  ## 使用须知 &gt; [!TIP] &gt; 图片越大或压缩等级越高，处理时间可能越长，请您耐心等待。  &gt; [!WARNING] &gt; **处理时间提醒** &gt; 在访问量较高时，处理时间可能进一步延长。如果您的业务对返回时间比较敏感，建议预留充足的处理时间。  ### 请求与响应格式 - 请求必须使用 &#x60;multipart/form-data&#x60; 格式上传文件。 - 成功响应将直接返回压缩后的文件二进制流 (&#x60;image/_*&#x60;)，并附带 &#x60;Content-Disposition&#x60; 头，建议客户端根据此头信息保存文件。  ## 参数详解 ### &#x60;level&#x60; (压缩等级) 这是一个从 &#x60;1&#x60; 到 &#x60;5&#x60; 的整数，它决定了压缩的强度和策略，数字越小，压缩率越高。所有等级都经过精心调校，以在最大化压缩率的同时保证出色的视觉质量。 - &#x60;1&#x60;: **极限压缩** (推荐，体积最小，画质优异) - &#x60;2&#x60;: **高效压缩** - &#x60;3&#x60;: **智能均衡** (默认选项) - &#x60;4&#x60;: **画质优先** - &#x60;5&#x60;: **专业保真** (压缩率稍低，保留最多图像信息)  ## 错误处理指南 - **400 Bad Request**: 通常因为没有上传文件，或者 &#x60;level&#x60; 参数不在 1-5 的范围内。 - **500 Internal Server Error**: 如果在压缩过程中服务器发生内部错误，会返回此状态码。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    File _file = new File("/path/to/file"); // File | 支持PNG, JPG, JPEG等常见图片格式。文件大小不超过15MB。
    Integer level = 1; // Integer | 压缩强度 (1-5)，默认为 3。数字越小，压缩率越高。
    String format = "png"; // String | 输出图片格式，可以是 'png' 或 'jpeg'。
    try {
      File result = apiInstance.postImageCompress(_file, level, format);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageCompress");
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
| **_file** | **File**| 支持PNG, JPG, JPEG等常见图片格式。文件大小不超过15MB。 | |
| **level** | **Integer**| 压缩强度 (1-5)，默认为 3。数字越小，压缩率越高。 | [optional] [default to 3] [enum: 1, 2, 3, 4, 5] |
| **format** | **String**| 输出图片格式，可以是 &#39;png&#39; 或 &#39;jpeg&#39;。 | [optional] [default to png] [enum: png, jpeg] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: image/*, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 压缩成功响应。响应是压缩后的图片二进制数据。返回格式会依据你选择的目标格式变化，默认是 PNG 图片数据。 |  * Content-Disposition - 提示客户端文件下载为压缩后的文件。建议扩展名与输出格式一致。 <br>  |
| **400** | 请求无效。可能是未上传文件、文件格式不受支持或参数错误。 |  -  |
| **500** | 服务器内部错误。压缩过程中发生错误。 |  -  |

<a id="postImageDecode"></a>
# **postImageDecode**
> File postImageDecode(width, height, maxWidth, maxHeight, format, colorMode, fit, background, _file, url)

解码并缩放图片

在 RAM 和 Flash 极其有限的设备上解码图片是一项繁重的任务。这个接口专为 IoT 和嵌入式开发设计，将复杂的图像解码和缩放操作转移到云端，直接输出适用于单片机屏幕的二进制像素流。  ## 功能概述 此接口提供了灵活的云端图像预处理能力，帮助硬件开发者跳过繁琐的图像处理逻辑： - **直接推流渲染**：如果选择输出纯像素流（如 RGB565），单片机收到网络数据后无需解析文件头，可直接将其写入显存，实现极低内存占用的边下边播。 - **完美适配屏幕**：无需在设备端编写裁剪或补边代码。只需传入目标屏幕的物理分辨率，接口会自动完成等比缩放、居中补色或铺满裁剪，确保最终显示画面不变形。 - **精准内存分配**：在动态缩放图片的场景下，服务端会在 HTTP 响应头中提前注入 &#x60;X-Image-Width&#x60; 和 &#x60;X-Image-Height&#x60;，方便设备在读取真实的二进制数据前进行准确的内存分配。  ## 使用须知 - **请求格式**：无论是上传本地文件还是传递图片链接，请求体都必须使用 &#x60;multipart/form-data&#x60; 编码格式。 - **网络资源获取**：当您选择传递图片链接时，服务端会自动尝试获取该资源。请确保您提供的图片链接是公网直接可访问的，且不需要任何形式的登录鉴权。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    Integer width = 800; // Integer | 目标宽度，单位是像素。可以单独传，也可以和 `height` 一起传。与 `max_width`、`max_height` 互斥。
    Integer height = 600; // Integer | 目标高度，单位是像素。可以单独传，也可以和 `width` 一起传。与 `max_width`、`max_height` 互斥。
    Integer maxWidth = 56; // Integer | 最大宽度，单位是像素。只有在不传 `width`、`height` 时才生效，会按原比例缩放。
    Integer maxHeight = 56; // Integer | 最大高度，单位是像素。只有在不传 `width`、`height` 时才生效，会按原比例缩放。
    String format = "bmp"; // String | 输出格式。可以传 `bmp`、`rgb565` 或 `rgb888`，不传时默认是 `bmp`。
    String colorMode = "RGB565"; // String | BMP 输出的颜色模式。只有在 `format=bmp` 时才生效，可以传 `RGB565` 或 `RGB888`，不传时默认是 `RGB888`。
    String fit = "contain"; // String | 缩放模式。可以传 `contain`、`cover` 或 `fill`，不传时默认是 `contain`。当传 `cover` 或 `fill` 时，`width` 和 `height` 都要传。
    String background = "black"; // String | 背景色。可以传 `black`、`white` 或 `#RRGGBB`，不传时默认是 `black`。
    File _file = new File("/path/to/file"); // File | 要处理的图片文件。这个接口适合直接上传 JPG、JPEG、PNG、WebP、BMP 等常见格式。
    URI url = new URI(); // URI | 要处理的图片链接。适合不方便直接上传文件时使用。
    try {
      File result = apiInstance.postImageDecode(width, height, maxWidth, maxHeight, format, colorMode, fit, background, _file, url);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageDecode");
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
| **width** | **Integer**| 目标宽度，单位是像素。可以单独传，也可以和 &#x60;height&#x60; 一起传。与 &#x60;max_width&#x60;、&#x60;max_height&#x60; 互斥。 | [optional] |
| **height** | **Integer**| 目标高度，单位是像素。可以单独传，也可以和 &#x60;width&#x60; 一起传。与 &#x60;max_width&#x60;、&#x60;max_height&#x60; 互斥。 | [optional] |
| **maxWidth** | **Integer**| 最大宽度，单位是像素。只有在不传 &#x60;width&#x60;、&#x60;height&#x60; 时才生效，会按原比例缩放。 | [optional] |
| **maxHeight** | **Integer**| 最大高度，单位是像素。只有在不传 &#x60;width&#x60;、&#x60;height&#x60; 时才生效，会按原比例缩放。 | [optional] |
| **format** | **String**| 输出格式。可以传 &#x60;bmp&#x60;、&#x60;rgb565&#x60; 或 &#x60;rgb888&#x60;，不传时默认是 &#x60;bmp&#x60;。 | [optional] [default to bmp] [enum: bmp, rgb565, rgb888] |
| **colorMode** | **String**| BMP 输出的颜色模式。只有在 &#x60;format&#x3D;bmp&#x60; 时才生效，可以传 &#x60;RGB565&#x60; 或 &#x60;RGB888&#x60;，不传时默认是 &#x60;RGB888&#x60;。 | [optional] [default to RGB888] [enum: RGB565, RGB888] |
| **fit** | **String**| 缩放模式。可以传 &#x60;contain&#x60;、&#x60;cover&#x60; 或 &#x60;fill&#x60;，不传时默认是 &#x60;contain&#x60;。当传 &#x60;cover&#x60; 或 &#x60;fill&#x60; 时，&#x60;width&#x60; 和 &#x60;height&#x60; 都要传。 | [optional] [default to contain] [enum: contain, cover, fill] |
| **background** | **String**| 背景色。可以传 &#x60;black&#x60;、&#x60;white&#x60; 或 &#x60;#RRGGBB&#x60;，不传时默认是 &#x60;black&#x60;。 | [optional] [default to black] |
| **_file** | **File**| 要处理的图片文件。这个接口适合直接上传 JPG、JPEG、PNG、WebP、BMP 等常见格式。 | [optional] |
| **url** | **URI**| 要处理的图片链接。适合不方便直接上传文件时使用。 | [optional] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: image/bmp, application/octet-stream, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 处理成功，直接返回图片二进制数据。&#x60;format&#x3D;bmp&#x60; 时返回 BMP 图片数据，&#x60;format&#x3D;rgb565&#x60; 或 &#x60;rgb888&#x60; 时返回原始二进制像素数据。 |  * X-Image-Width - 输出图片的实际宽度（像素）。 <br>  * X-Image-Height - 输出图片的实际高度（像素）。 <br>  * X-Output-Format - 本次响应使用的输出格式。 <br>  * X-Color-Mode - 本次响应使用的颜色模式。 <br>  * X-Source-Format - 源图片识别出的格式。 <br>  * X-Byte-Order - 当输出使用 16 位像素数据时返回字节序信息。 <br>  |
| **400** | 请求参数不正确，或者传入的文件和链接都不是可处理的图片内容。 |  -  |
| **413** | 上传图片体积、拉取到的图片体积、源图片像素，或者输出图片像素超过限制。 |  -  |
| **500** | 服务器处理失败，例如图片编码阶段发生错误。 |  -  |
| **502** | 图片下载失败，或者图片链接返回的不是可识别的图片内容。 |  -  |
| **503** | 当前图片处理任务过多，或者暂时无法获取图片。 |  -  |
| **504** | 获取图片超时。 |  -  |

<a id="postImageFrombase64"></a>
# **postImageFrombase64**
> PostImageFrombase64200Response postImageFrombase64(postImageFrombase64Request)

通过Base64编码上传图片

当你需要在前端处理完图片（比如裁剪、加滤镜后），不通过传统表单，而是直接上传图片的场景，这个接口就派上用场了。  ## 功能概述 你只需要将图片的 Base64 编码字符串发送过来，我们就会把它解码、保存为图片文件，并返回一个可供访问的公开 URL。  ## 使用须知  &gt; [!IMPORTANT] &gt; **关于 &#x60;imageData&#x60; 格式** &gt; 你发送的 &#x60;imageData&#x60; 字符串必须是完整的 Base64 Data URI 格式，它需要包含 MIME 类型信息，例如 &#x60;data:image/png;base64,iVBORw0KGgo...&#x60;。缺少 &#x60;data:image/...;base64,&#x60; 前缀将导致解码失败。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    PostImageFrombase64Request postImageFrombase64Request = new PostImageFrombase64Request(); // PostImageFrombase64Request | 
    try {
      PostImageFrombase64200Response result = apiInstance.postImageFrombase64(postImageFrombase64Request);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageFrombase64");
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
| **postImageFrombase64Request** | [**PostImageFrombase64Request**](PostImageFrombase64Request.md)|  | |

### Return type

[**PostImageFrombase64200Response**](PostImageFrombase64200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 上传成功！返回图片的访问地址。 |  -  |
| **400** | 请求失败。可能的原因有：请求体不是有效的JSON，缺少 &#x60;imageData&#x60; 字段，或者 &#x60;imageData&#x60; 的内容不是有效的Base64 Data URI。 |  -  |
| **500** | 服务器内部错误。在解码或保存图片文件时发生了未知错误。请稍后重试。 |  -  |

<a id="postImageMatting"></a>
# **postImageMatting**
> PostImageMatting200Response postImageMatting(backgroundColor, featherPx, _file, imageBase64, imageName, jpegQuality, model, outFormat, output, threshold, url)

图片抠图（背景移除）

还在用套索工具一点点抠图？或者想给应用加个一键制作证件照的功能？这个接口能帮你全自动识别图片主体，瞬间剥离复杂背景。  ## 功能概述 只需提供一张图片，接口会在云端跑强大的分割模型，并直接返回处理好的结果。接口支持高度的定制化，你可以： - **选择分割模型 (&#x60;model&#x60;)**：根据图片类型，在“通用”、“轻量快速”、“人像特化”及“高锐利度边缘”等模型之间自由切换。 - **自定义输出内容 (&#x60;output&#x60;)**：默认返回一张清爽的透明背景主体图（&#x60;cutout&#x60;）。如果需要做进一步的设计处理，你也可以选择获取灰度的 alpha 蒙版（&#x60;mask&#x60;），或是直接将主体合成到指定的纯色背景上（&#x60;background&#x60;）。 - **细节精修**：提供 &#x60;threshold&#x60; (二值化去半透明) 与 &#x60;feather_px&#x60; (高斯羽化) 两种精修参数，让抠出来的边缘更自然贴合。  ## 使用须知 **互斥的图片输入**：为了防止冲突，&#x60;file&#x60;、&#x60;url&#x60; 和 &#x60;image_base64&#x60; 三种输入方式只能选择其中一种进行提交。  **输出格式限制**：如果你指定了输出图片格式为 &#x60;jpeg&#x60;，由于 JPEG 不支持透明通道，因此你必须同时将输出模式设置为 &#x60;output&#x3D;background&#x60;，否则请求会报错。  **大小限制**：单张上传的图片大小上限为 16MB。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String backgroundColor = "backgroundColor_example"; // String | 合成的底色。仅在 output=background 时生效。
    Integer featherPx = 56; // Integer | 对 alpha 蒙版进行高斯羽化的像素半径，范围 [0, 64]。边缘显得生硬时可以用来柔化边缘。
    File _file = new File("/path/to/file"); // File | 待抠图的本地图片文件。支持 PNG、JPEG、WebP 等常见格式。请勿与 url 或 image_base64 同时提交。
    String imageBase64 = "imageBase64_example"; // String | 图片的 Base64 字符串。可以携带完整的 Data URI 前缀。请勿与 file 或 url 同时提交。
    String imageName = "imageName_example"; // String | 自定义图片文件名。传链接或纯 Base64 时建议一起传，便于保留扩展名特征；此名称也会体现在响应结构中。
    Integer jpegQuality = 56; // Integer | JPEG 压缩质量，范围 1 到 100。仅在 out_format=jpeg 时才生效。
    String model = "general"; // String | 选择图像分割模型。不同模型适用不同场景，不传时默认使用通用场景模型。
    String outFormat = "png"; // String | 期望返回的图片文件格式。不传默认 png。注意 jpeg 格式不支持透明。
    String output = "cutout"; // String | 输出内容的形态。不传时默认输出 cutout。
    BigDecimal threshold = new BigDecimal(78); // BigDecimal | alpha 二值化阈值，范围 [0, 1)。设置大于 0 时会滤除半透明像素，边缘更锐利。不传则保持原生渐变。
    URI url = new URI(); // URI | 公网可直接访问的图片地址。请勿与 file 或 image_base64 同时提交。
    try {
      PostImageMatting200Response result = apiInstance.postImageMatting(backgroundColor, featherPx, _file, imageBase64, imageName, jpegQuality, model, outFormat, output, threshold, url);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageMatting");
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
| **backgroundColor** | **String**| 合成的底色。仅在 output&#x3D;background 时生效。 | [optional] |
| **featherPx** | **Integer**| 对 alpha 蒙版进行高斯羽化的像素半径，范围 [0, 64]。边缘显得生硬时可以用来柔化边缘。 | [optional] |
| **_file** | **File**| 待抠图的本地图片文件。支持 PNG、JPEG、WebP 等常见格式。请勿与 url 或 image_base64 同时提交。 | [optional] |
| **imageBase64** | **String**| 图片的 Base64 字符串。可以携带完整的 Data URI 前缀。请勿与 file 或 url 同时提交。 | [optional] |
| **imageName** | **String**| 自定义图片文件名。传链接或纯 Base64 时建议一起传，便于保留扩展名特征；此名称也会体现在响应结构中。 | [optional] |
| **jpegQuality** | **Integer**| JPEG 压缩质量，范围 1 到 100。仅在 out_format&#x3D;jpeg 时才生效。 | [optional] |
| **model** | **String**| 选择图像分割模型。不同模型适用不同场景，不传时默认使用通用场景模型。 | [optional] [default to general] [enum: general, fast, portrait, sharp] |
| **outFormat** | **String**| 期望返回的图片文件格式。不传默认 png。注意 jpeg 格式不支持透明。 | [optional] [default to png] [enum: png, webp, jpeg] |
| **output** | **String**| 输出内容的形态。不传时默认输出 cutout。 | [optional] [default to cutout] [enum: cutout, mask, background] |
| **threshold** | **BigDecimal**| alpha 二值化阈值，范围 [0, 1)。设置大于 0 时会滤除半透明像素，边缘更锐利。不传则保持原生渐变。 | [optional] |
| **url** | **URI**| 公网可直接访问的图片地址。请勿与 file 或 image_base64 同时提交。 | [optional] |

### Return type

[**PostImageMatting200Response**](PostImageMatting200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 抠图成功，返回结果图片的 Base64 数据与基础图像信息。 |  -  |
| **400** | 请求参数有误。常见原因包括：缺少图片来源、同时提交了多个来源、格式互相冲突等。 |  -  |
| **413** | 提交的图片大小超出了云端限制（最大 16MB）。 |  -  |
| **415** | 不支持的文件格式。请确保提交的是常见的静态图片（PNG、JPEG、WebP）。 |  -  |
| **502** | 图像抓取失败或处理过程中发生网络波动，请稍后再试。 |  -  |
| **503** | 抠图服务暂时不可用或排队队列已满。 |  -  |

<a id="postImageMotou"></a>
# **postImageMotou**
> File postImageMotou(bgColor, _file, imageUrl)

生成摸摸头GIF

除了使用QQ头像，你还可以通过上传自己的图片或提供图片URL来制作独一无二的摸摸头GIF。  ## 功能概述 此接口通过POST方法，支持两种方式生成GIF： 1.  **图片URL**：在表单中提供 &#x60;image_url&#x60; 字段。 2.  **上传图片**：在表单中上传 &#x60;file&#x60; 文件。  ## 使用须知 - **响应格式**：接口成功时直接返回 &#x60;image/gif&#x60; 格式的二进制数据。 - **参数优先级**：如果同时提供了 &#x60;image_url&#x60; 和上传的 &#x60;file&#x60; 文件，系统将 **优先使用 &#x60;image_url&#x60;**。 - **背景颜色**：同样支持 &#x60;bg_color&#x60; 表单字段来控制GIF背景。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String bgColor = "white"; // String | GIF的背景颜色。可选值为 'white', 'black', 'transparent'。
    File _file = new File("/path/to/file"); // File | 上传的图片文件。支持JPG、PNG、GIF等常见格式。
    URI imageUrl = new URI(); // URI | 图片的URL地址。如果提供此项，将优先使用该URL的图片。
    try {
      File result = apiInstance.postImageMotou(bgColor, _file, imageUrl);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageMotou");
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
| **bgColor** | **String**| GIF的背景颜色。可选值为 &#39;white&#39;, &#39;black&#39;, &#39;transparent&#39;。 | [optional] [enum: white, black, transparent] |
| **_file** | **File**| 上传的图片文件。支持JPG、PNG、GIF等常见格式。 | [optional] |
| **imageUrl** | **URI**| 图片的URL地址。如果提供此项，将优先使用该URL的图片。 | [optional] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: image/gif, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 生成成功！响应体是GIF格式的图片二进制数据。 |  -  |
| **400** | 请求参数错误。必须提供 &#39;image_url&#39; 或上传 &#39;file&#39; 文件两者中的一个。 |  -  |
| **500** | 服务器内部错误。可能的原因包括：从URL获取图片失败、处理上传文件失败，或在生成GIF过程中发生错误。 |  -  |

<a id="postImageNsfw"></a>
# **postImageNsfw**
> PostImageNsfw200Response postImageNsfw(_file, url)

图片敏感检测

这是一个图片内容审核接口，自动识别图片中的违规内容并返回处理建议。  ## 功能概述 上传图片文件或提供图片URL，接口会自动分析图片内容，返回是否违规、风险等级和处理建议。适合对接到用户上传流程中，实现自动化内容审核。  ## 返回字段说明 - **is_nsfw**: 是否判定为违规内容，&#x60;true&#x60; 表示违规，&#x60;false&#x60; 表示正常 - **nsfw_score**: 违规内容置信度，0-1 之间，越高表示越可能违规 - **normal_score**: 正常内容置信度，0-1 之间，与 nsfw_score 互补 - **suggestion**: 处理建议   - &#x60;pass&#x60;: 内容正常，可以直接放行   - &#x60;review&#x60;: 存在风险，建议转人工复核   - &#x60;block&#x60;: 高风险内容，建议直接拦截 - **risk_level**: 风险等级   - &#x60;low&#x60;: 低风险   - &#x60;medium&#x60;: 中风险   - &#x60;high&#x60;: 高风险 - **label**: 内容标签，&#x60;nsfw&#x60; 或 &#x60;normal&#x60; - **confidence**: 模型对当前判断的整体置信度 - **inference_time_ms**: 模型推理耗时，单位毫秒

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");
    
    // Configure HTTP bearer authorization: BearerAuth
    HttpBearerAuth BearerAuth = (HttpBearerAuth) defaultClient.getAuthentication("BearerAuth");
    BearerAuth.setBearerToken("BEARER TOKEN");

    ImageApi apiInstance = new ImageApi(defaultClient);
    File _file = new File("/path/to/file"); // File | 要检测的图片文件。支持 JPG、JPEG、PNG、GIF、WebP 格式，最大 20MB。
    URI url = new URI(); // URI | 图片的 URL 地址。如果同时提供 file 和 url，将优先使用 file。
    try {
      PostImageNsfw200Response result = apiInstance.postImageNsfw(_file, url);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageNsfw");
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
| **_file** | **File**| 要检测的图片文件。支持 JPG、JPEG、PNG、GIF、WebP 格式，最大 20MB。 | [optional] |
| **url** | **URI**| 图片的 URL 地址。如果同时提供 file 和 url，将优先使用 file。 | [optional] |

### Return type

[**PostImageNsfw200Response**](PostImageNsfw200Response.md)

### Authorization

[BearerAuth](../README.md#BearerAuth)

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 检测成功！返回图片的 NSFW 分析结果。 |  -  |
| **400** | 请求参数错误。可能是未提供图片、文件格式不支持或文件过大。 |  -  |
| **413** | 文件过大。上传的图片超过了 20MB 的限制。 |  -  |
| **500** | 服务器内部错误。在处理图片或进行 NSFW 检测时发生错误。 |  -  |

<a id="postImageOcr"></a>
# **postImageOcr**
> PostImageOcr200Response postImageOcr(enableCls, _file, imageBase64, imageName, needLocation, returnMarkdown, url)

通用 OCR 文字识别

无论您是需要实现票据的自动化录入，还是在网页前端对图片上的文字进行坐标框选，这个高精度的 OCR 接口都能为您提供强大的基础能力。  ## 功能概述 &gt; [!IMPORTANT] &gt; 如果您只关心图片上写了什么（例如截图取字或内容安全审核），强烈建议将 &#x60;need_location&#x60; 设置为 &#x60;false&#x60;。这会大幅精简返回的 JSON 数据体积，提升网络传输与系统解析效率。  除了常规的图片转文字，这个接口还针对实际开发场景做了一些实用设计： - **前端文字高亮与结构化分析**：默认返回每一段文字的矩形坐标和四个顶点坐标。这非常适合使用 Canvas 在原图上画框高亮，或者在后端根据相对位置提取票据中的键值对信息。 - **复杂拍摄环境下的抗畸变**：针对手机拍摄导致的旋转或倾斜，可以开启 &#x60;enable_cls&#x3D;true&#x60;。服务端在识别前会自动进行方向预校正，显著提升识别准确率。 - **灵活的输入与请求要求**：接口支持 &#x60;file&#x60;、&#x60;url&#x60; 或 &#x60;image_base64&#x60; 三种方式输入。请确保请求格式为 &#x60;multipart/form-data&#x60;，且图片链接在公网可直接访问。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String enableCls = "true"; // String | 是否开启额外的文字方向校正。请传 `true` 或 `false`，不传时默认是 `false`。
    File _file = new File("/path/to/file"); // File | 待识别的图片文件。支持 JPG、JPEG、PNG、BMP、GIF、WebP 等常见格式，最大不超过 10MB。请勿与 url 或 image_base64 同时提交。
    String imageBase64 = "imageBase64_example"; // String | 图片的 Base64 字符串。可以传完整 Data URI，也可以只传纯 Base64 内容。请勿与 file 或 url 同时提交。
    String imageName = "imageName_example"; // String | 自定义图片文件名。传链接或纯 Base64 时建议一起传，便于保留或推断扩展名。
    String needLocation = "true"; // String | 是否返回文字坐标信息。请传 `true` 或 `false`，不传时默认是 `true`。
    String returnMarkdown = "true"; // String | 是否额外返回整理后的 Markdown 文本。请传 `true` 或 `false`，不传时默认是 `false`。
    URI url = new URI(); // URI | 公网可直接访问的图片地址。请勿与 file 或 image_base64 同时提交。
    try {
      PostImageOcr200Response result = apiInstance.postImageOcr(enableCls, _file, imageBase64, imageName, needLocation, returnMarkdown, url);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageOcr");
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
| **enableCls** | **String**| 是否开启额外的文字方向校正。请传 &#x60;true&#x60; 或 &#x60;false&#x60;，不传时默认是 &#x60;false&#x60;。 | [optional] [default to false] [enum: true, false] |
| **_file** | **File**| 待识别的图片文件。支持 JPG、JPEG、PNG、BMP、GIF、WebP 等常见格式，最大不超过 10MB。请勿与 url 或 image_base64 同时提交。 | [optional] |
| **imageBase64** | **String**| 图片的 Base64 字符串。可以传完整 Data URI，也可以只传纯 Base64 内容。请勿与 file 或 url 同时提交。 | [optional] |
| **imageName** | **String**| 自定义图片文件名。传链接或纯 Base64 时建议一起传，便于保留或推断扩展名。 | [optional] |
| **needLocation** | **String**| 是否返回文字坐标信息。请传 &#x60;true&#x60; 或 &#x60;false&#x60;，不传时默认是 &#x60;true&#x60;。 | [optional] [default to true] [enum: true, false] |
| **returnMarkdown** | **String**| 是否额外返回整理后的 Markdown 文本。请传 &#x60;true&#x60; 或 &#x60;false&#x60;，不传时默认是 &#x60;false&#x60;。 | [optional] [default to false] [enum: true, false] |
| **url** | **URI**| 公网可直接访问的图片地址。请勿与 file 或 image_base64 同时提交。 | [optional] |

### Return type

[**PostImageOcr200Response**](PostImageOcr200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 识别成功，返回统一的 OCR 结果对象。默认会带坐标信息；当 &#x60;need_location&#x3D;false&#x60; 时，坐标相关字段会省略。 |  -  |
| **400** | 请求参数不正确，比如没有传图片来源、提交了多重图片来源，或者布尔参数和 Base64 格式不合法。 |  -  |
| **413** | 图片大小超过当前限制。 |  -  |
| **415** | 上传内容不是可识别的常见图片格式。 |  -  |
| **502** | 识别处理失败，请稍后重试。 |  -  |
| **503** | 文字识别服务暂时不可用，请稍后再试。 |  -  |

<a id="postImageSpeechless"></a>
# **postImageSpeechless**
> File postImageSpeechless(postImageSpeechlessRequest)

生成你们怎么不说话了表情包

你们怎么不说话了？是不是都在偷偷玩Uapi，求求你们不要玩Uapi了  ## 使用须知 - **响应格式**：接口成功时直接返回 &#x60;image/png&#x60; 格式的二进制数据。 - **文字内容**：至少需要提供 &#x60;top_text&#x60;（上方文字）或 &#x60;bottom_text&#x60;（下方文字）之一。 - **梗图逻辑**：上方描述某个行为，下方通常以「们」开头表示劝阻，形成戏谑的对比效果。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    PostImageSpeechlessRequest postImageSpeechlessRequest = new PostImageSpeechlessRequest(); // PostImageSpeechlessRequest | 包含表情包文字内容的JSON对象。至少需要提供上方或下方文字之一。
    try {
      File result = apiInstance.postImageSpeechless(postImageSpeechlessRequest);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageSpeechless");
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
| **postImageSpeechlessRequest** | [**PostImageSpeechlessRequest**](PostImageSpeechlessRequest.md)| 包含表情包文字内容的JSON对象。至少需要提供上方或下方文字之一。 | |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: image/png, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 生成成功！响应体是PNG格式的表情包图片二进制数据。 |  -  |
| **400** | 请求参数错误。必须提供 &#39;top_text&#39; 或 &#39;bottom_text&#39; 至少其中之一。 |  -  |
| **500** | 服务器内部错误。在生成表情包图片过程中发生错误。 |  -  |

<a id="postImageSvg"></a>
# **postImageSvg**
> File postImageSvg(format, width, height, quality, _file)

SVG转图片

需要将灵活的 SVG 矢量图形转换为常见的光栅图像格式吗？这个接口可以帮你轻松实现。  ## 功能概述 上传一个 SVG 文件，并指定目标格式（如 PNG、JPEG 等），接口将返回转换后的图像。你还可以调整输出图像的尺寸和（对于JPEG）压缩质量，以满足不同场景的需求。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ImageApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    ImageApi apiInstance = new ImageApi(defaultClient);
    String format = "png"; // String | 输出图像的目标格式。支持的值：`png`, `jpeg`, `jpg`, `gif`, `tiff`, `bmp`。
    Integer width = 56; // Integer | 输出图像的宽度（像素）。如果省略，将根据 `height` 保持宽高比，或者使用 SVG 的原始宽度。
    Integer height = 56; // Integer | 输出图像的高度（像素）。如果省略，将根据 `width` 保持宽高比，或者使用 SVG 的原始高度。
    Integer quality = 90; // Integer | JPEG 图像的压缩质量（1-100）。仅当 `format` 为 `jpeg` 或 `jpg` 时有效。
    File _file = new File("/path/to/file"); // File | 支持SVG文件
    try {
      File result = apiInstance.postImageSvg(format, width, height, quality, _file);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ImageApi#postImageSvg");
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
| **format** | **String**| 输出图像的目标格式。支持的值：&#x60;png&#x60;, &#x60;jpeg&#x60;, &#x60;jpg&#x60;, &#x60;gif&#x60;, &#x60;tiff&#x60;, &#x60;bmp&#x60;。 | [optional] [default to png] [enum: png, jpeg, jpg, gif, tiff, bmp] |
| **width** | **Integer**| 输出图像的宽度（像素）。如果省略，将根据 &#x60;height&#x60; 保持宽高比，或者使用 SVG 的原始宽度。 | [optional] |
| **height** | **Integer**| 输出图像的高度（像素）。如果省略，将根据 &#x60;width&#x60; 保持宽高比，或者使用 SVG 的原始高度。 | [optional] |
| **quality** | **Integer**| JPEG 图像的压缩质量（1-100）。仅当 &#x60;format&#x60; 为 &#x60;jpeg&#x60; 或 &#x60;jpg&#x60; 时有效。 | [optional] [default to 90] |
| **_file** | **File**| 支持SVG文件 | [optional] |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: image/*, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 转换成功！响应体是转换后图像的二进制数据。 |  -  |
| **400** | 请求无效。可能是未上传文件或指定了不支持的输出格式。 |  -  |
| **500** | 服务器内部错误。SVG 渲染或文件处理过程中发生错误。 |  -  |

