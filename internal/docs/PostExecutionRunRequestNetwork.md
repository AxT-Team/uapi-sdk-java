

# PostExecutionRunRequestNetwork

沙盒的网络访问策略。未提供时默认采用 offline 断网模式。

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**allowHosts** | **List&lt;String&gt;** | public 模式下允许访问的主机列表（限纯域名或IP）。最多 16 项。 |  [optional] |
|**allowPorts** | **List&lt;Integer&gt;** | public 模式下允许访问的目标端口。未提供时默认为 80 和 443。 |  [optional] |
|**mode** | [**ModeEnum**](#ModeEnum) | offline: 完全断网；public: 受控公网访问；internal: 自由访问网络。 |  [optional] |



## Enum: ModeEnum

| Name | Value |
|---- | -----|
| OFFLINE | &quot;offline&quot; |
| PUBLIC | &quot;public&quot; |
| INTERNAL | &quot;internal&quot; |



