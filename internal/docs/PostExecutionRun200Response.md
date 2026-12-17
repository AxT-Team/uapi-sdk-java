

# PostExecutionRun200Response


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**cached** | **Boolean** | 是否命中执行缓存（当前总是为 false）。 |  [optional] |
|**compileMs** | **Integer** | 编译耗时（毫秒）。解释型语言通常为 0。 |  [optional] |
|**error** | **String** | 环境层面的简短错误原因。无额外错误时为 null。 |  [optional] |
|**exitCode** | **Integer** | 进程退出码。若进程未正常产生退出码则返回 null。 |  [optional] |
|**language** | **String** | 执行环境实际使用的语言名称。 |  [optional] |
|**runMs** | **Integer** | 用户程序实际运行的耗时（毫秒）。 |  [optional] |
|**securityMode** | **String** | 执行环境的安全策略说明，主要用于诊断回溯。 |  [optional] |
|**signal** | **Integer** | 导致进程终止的信号编号（非信号终止时为 null）。 |  [optional] |
|**status** | [**StatusEnum**](#StatusEnum) | 用户程序的最终状态。 |  [optional] |
|**stderr** | **String** | 程序的标准错误或编译器诊断信息。 |  [optional] |
|**stderrTruncated** | **Boolean** | 标准错误是否因为超出限制被截断。 |  [optional] |
|**stdout** | **String** | 程序的标准输出。 |  [optional] |
|**stdoutTruncated** | **Boolean** | 标准输出是否因为超出限制被截断。 |  [optional] |
|**timedOut** | **Boolean** | 是否因超过 timeout_ms 限制被终止。 |  [optional] |
|**totalMs** | **Integer** | 执行环境内部调度的总耗时（毫秒）。 |  [optional] |



## Enum: StatusEnum

| Name | Value |
|---- | -----|
| SUCCESS | &quot;success&quot; |
| COMPILE_ERROR | &quot;compile_error&quot; |
| RUNTIME_ERROR | &quot;runtime_error&quot; |
| TIMEOUT | &quot;timeout&quot; |



