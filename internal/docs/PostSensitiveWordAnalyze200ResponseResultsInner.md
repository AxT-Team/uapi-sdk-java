

# PostSensitiveWordAnalyze200ResponseResultsInner


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**category** | [**CategoryEnum**](#CategoryEnum) |  |  [optional] |
|**confidence** | **BigDecimal** |  |  [optional] |
|**k** | **String** |  |  [optional] |
|**label** | [**LabelEnum**](#LabelEnum) |  |  [optional] |



## Enum: CategoryEnum

| Name | Value |
|---- | -----|
| SAFE | &quot;safe&quot; |
| THREAT | &quot;threat&quot; |
| PORN | &quot;porn&quot; |
| FRAUD | &quot;fraud&quot; |
| INSULT | &quot;insult&quot; |
| POLITICAL | &quot;political&quot; |



## Enum: LabelEnum

| Name | Value |
|---- | -----|
| SENSITIVE | &quot;sensitive&quot; |
| NORMAL | &quot;normal&quot; |



