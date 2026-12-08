# HTTP integration usage

## Request builders and adapters

Use SDK request builders/adapters for infra-plane API calls. They centralize endpoint construction, authentication headers, response handling, and `ProcessingResult` status conversion.

## HTTP-client fallback

The SDK uses core HTTP clients in the intended secure order:

```text
custom secure client -> default secure client -> trust-all fallback
```

The trust-all client is insecure and must remain an explicit fallback/development mechanism, never the preferred production client.

## Response handling

Do not manually parse infra-plane responses when the SDK already has a response handler or adapter contract. Preserve the original status, body, and error information so operators receive accurate `ProcessingResult` diagnostics.

## Failure handling

A failed request builder result means the operation did not complete. L2 code should stop the current processing path or apply an explicit domain fallback; it must not treat missing data as successful empty data.
