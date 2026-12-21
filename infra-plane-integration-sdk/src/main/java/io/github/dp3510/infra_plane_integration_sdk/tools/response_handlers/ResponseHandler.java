package io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers;
// java
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpResponse;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

public class ResponseHandler {
    
    private boolean validateInputArgs(
        String uri,
        HttpResponse<String> response
    ) {
        if (uri == null || uri.isEmpty() || uri.isBlank()) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, variable [uri] is null, empty or blank.");
            return false;
        }
        if (response == null) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, variable [response] is null.");
            return false;
        }
        if (response.body() == null) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, variable [response.body()] is null.");
            return false;
        }

        return true;
    }

    private ProcessingResult<Boolean> checkResponseStatus(
        String uri,
        HttpResponse<String> response
    ) {
        if (!validateInputArgs(uri, response))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle response, some of its values is null.");
            
        try {
            if (response.body() == null)
                return ProcessingResult.error(LogStatus.ERROR, "Response.body from [" + uri + "], is null.");

            if (response.statusCode() != 200) {
                String body = response.body();
                String truncatedBody = body.length() > 200 ? body.substring(0, 200) : body;

                return ProcessingResult.error(LogStatus.ERROR, "Response status code from [" + uri + "] is [" + response.statusCode() +
                "], response body [" + truncatedBody + "].");
            }

            return ProcessingResult.success(LogStatus.INFO, "Successfully checked response status from [" + uri + "].");
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while checking reponse status from [" + uri + "]", e);            
        }
    }

    public ProcessingResult<JsonNode> handle(
        HttpResponse<String> response
    ) {
        if (response == null || response.uri() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle response, variable [response] or [response.uri()] is null.");

        String uri = response.uri().toString();

        ProcessingResult<Boolean> checkResponseStatusResult = checkResponseStatus(response.uri().toString(), response);
        if (!checkResponseStatusResult.getSuccess())
            return ProcessingResult.error(LogStatus.ERROR, checkResponseStatusResult.getMessage());

        try {
            return parseEnvelope(uri, response.body());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while parsing reponse from [" + response.uri().toString() + "]", e);
        }
    }

    // parses the JSON ProcessingResult envelope shared by every infra-plane
    // endpoint; extracted so the binary fetch error path can reuse it on the
    // non-2xx JSON body without a String-typed HttpResponse
    private ProcessingResult<JsonNode> parseEnvelope(
        String uri,
        String body
    ) {
        try {
            ObjectMapper mapper = ModuleManager.getObjectMapper();

            if (mapper == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot handle response from [" + uri + "], object mapper is null.");

            JsonNode jsonResponse = mapper.readTree(body);

            if (jsonResponse == null) {
                String truncatedBody = body.length() > 200 ? body.substring(0, 200) : body;

                return ProcessingResult.error(LogStatus.ERROR, "Response from [" + uri + "] is empty, body [" + truncatedBody + "].");
            }

            JsonNode successNode = jsonResponse.get("success");
            JsonNode logStatusNode = jsonResponse.get("logStatus");
            JsonNode messageNode = jsonResponse.get("message");

            if (successNode == null || logStatusNode == null || messageNode == null) {
                String truncatedBody = body.length() > 200 ? body.substring(0, 200) : body;

                return ProcessingResult.error(LogStatus.ERROR, "Response from [" + uri + "] is not a valid result envelope, body [" + truncatedBody + "].");
            }

            boolean success = successNode.asBoolean();
            String rawLogStatus = logStatusNode.asString();
            LogStatus logStatus;

            try {
                logStatus = LogStatus.valueOf(rawLogStatus);
            }
            catch (IllegalArgumentException e) {
                return ProcessingResult.error(LogStatus.ERROR, "Response from [" + uri + "] contains unsupported logStatus [" + rawLogStatus + "].");
            }

            String message = messageNode.asString();
            JsonNode data = jsonResponse.get("data");
            
            JsonNode stackTraceNode = jsonResponse.get("stackTrace");
            String stringStackTrace = null;

            if (stackTraceNode != null && !stackTraceNode.isNull())
                stringStackTrace = stackTraceNode.asString();

            if (!success) {
                if (stringStackTrace == null || stringStackTrace.isEmpty())
                    return ProcessingResult.error(logStatus, message, data);
                else
                    return ProcessingResult.error(logStatus, message, new Throwable(stringStackTrace), data);
            }
            
            return ProcessingResult.success(logStatus, message, data);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while parsing reponse from [" + uri + "]", e);
        }
    }

    // GET /infra-plane/universal/fetch-binary contract: a 200 response streams
    // raw application/octet-stream with NO envelope — the open InputStream is
    // returned to the caller inside BinaryArtifactContent (caller MUST close
    // it). Every non-2xx response carries a JSON ProcessingResult-shaped error
    // body, which is read (bounded) and parsed through the same envelope
    // logic as handle()
    public ProcessingResult<BinaryArtifactContent> handleBinary(
        HttpResponse<InputStream> response
    ) {
        if (response == null || response.uri() == null || response.body() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle binary response, variable [response], [response.uri()] or [response.body()] is null.");

        String uri = response.uri().toString();

        if (response.statusCode() == 200) {
            long contentLength = response.headers()
                .firstValueAsLong("Content-Length")
                .orElse(-1L);
            String contentType = response.headers()
                .firstValue("Content-Type")
                .orElse(null);

            return ProcessingResult.success(
                LogStatus.INFO,
                "Successfully received binary artifact from [" + uri + "].",
                new BinaryArtifactContent(response.body(), contentLength, contentType)
            );
        }

        // non-2xx: the body is the JSON error envelope, not octet-stream —
        // drain it bounded and map it through parseEnvelope
        String errorBody;
        try {
            errorBody = new String(readBounded(response.body(), MAX_BINARY_ERROR_BODY_BYTES), java.nio.charset.StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while reading binary error body from [" + uri + "]", e);
        }

        ProcessingResult<JsonNode> envelopeResult = parseEnvelope(uri, errorBody);

        if (envelopeResult == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle binary response from [" + uri + "], envelope result is null.");

        if (!envelopeResult.getSuccess()) {
            String stackTrace = envelopeResult.getStackTrace();

            // the envelope's JsonNode data cannot ride inside a
            // BinaryArtifactContent result — the failure class and message
            // are what callers act on
            if (stackTrace != null && !stackTrace.isEmpty())
                return ProcessingResult.error(envelopeResult.getLogStatus(), envelopeResult.getMessage(), new Throwable(stackTrace));

            return ProcessingResult.error(envelopeResult.getLogStatus(), envelopeResult.getMessage());
        }

        // a non-2xx status must never surface as success even if the envelope claims it
        return ProcessingResult.error(LogStatus.ERROR, "Response from [" + uri + "] has non-success status [" + response.statusCode() + "].");
    }

    // ceiling for the JSON error body drained from a failed fetch-binary —
    // error envelopes are small; anything larger is truncated before parsing
    private static final int MAX_BINARY_ERROR_BODY_BYTES = 64 * 1024;

    private static byte[] readBounded(
        InputStream input,
        int maxBytes
    ) throws IOException {
        byte[] buffer = new byte[maxBytes];
        int read = 0;
        int n;

        while (read < maxBytes && (n = input.read(buffer, read, maxBytes - read)) != -1)
            read += n;

        byte[] result = new byte[read];
        System.arraycopy(buffer, 0, result, 0, read);
        return result;
    }
}
