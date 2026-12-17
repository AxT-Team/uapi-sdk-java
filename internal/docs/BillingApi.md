# BillingApi

All URIs are relative to *https://uapis.cn*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getBillingBalance**](BillingApi.md#getBillingBalance) | **GET** /billing/balance | 查询账户余额与配额快照 |


<a id="getBillingBalance"></a>
# **getBillingBalance**
> GetBillingBalance200Response getBillingBalance()

查询账户余额与配额快照

使用 API Key 查询当前账户余额、积分与配额桶快照；匿名请求时返回当前访客 IP 的免费月度配额快照。

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.BillingApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://uapis.cn");

    BillingApi apiInstance = new BillingApi(defaultClient);
    try {
      GetBillingBalance200Response result = apiInstance.getBillingBalance();
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling BillingApi#getBillingBalance");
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

[**GetBillingBalance200Response**](GetBillingBalance200Response.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 成功返回余额与配额快照 |  -  |

