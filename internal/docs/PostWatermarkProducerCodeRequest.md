

# PostWatermarkProducerCodeRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**binding** | [**BindingEnum**](#BindingEnum) | 主体绑定的证件类型。组织需使用统一社会信用代码；个人可选身份证、手机号、护照或网号。 |  [optional] |
|**code** | **String** | 待校验的 27 位现成编码。填写后接口将直接执行合法性校验。 |  [optional] |
|**identifier** | **String** | 证件号实际内容。长度需匹配选择的类型（如统一社会信用代码 18 位、手机号 11 位）。 |  [optional] |
|**modelCode** | **String** | 4 位自定义模型或应用码（可选）。未提供时扩展段将默认填充 00000。 |  [optional] |
|**serviceType** | [**ServiceTypeEnum**](#ServiceTypeEnum) | 服务角色类型（仅在提供模型应用码时一同生效）。 |  [optional] |
|**subjectType** | [**SubjectTypeEnum**](#SubjectTypeEnum) | 主体类型是组织还是个人。 |  [optional] |



## Enum: BindingEnum

| Name | Value |
|---- | -----|
| USCC | &quot;uscc&quot; |
| ID | &quot;id&quot; |
| PHONE | &quot;phone&quot; |
| PASSPORT | &quot;passport&quot; |
| NETID | &quot;netid&quot; |



## Enum: ServiceTypeEnum

| Name | Value |
|---- | -----|
| GENERATION | &quot;generation&quot; |
| PROPAGATION | &quot;propagation&quot; |



## Enum: SubjectTypeEnum

| Name | Value |
|---- | -----|
| ORG | &quot;org&quot; |
| PERSON | &quot;person&quot; |



