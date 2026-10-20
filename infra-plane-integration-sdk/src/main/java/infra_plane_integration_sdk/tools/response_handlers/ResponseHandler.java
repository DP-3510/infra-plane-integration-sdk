package infra_plane_integration_sdk.tools.response_handlers;
// java
import java.net.http.HttpResponse;
// mvn
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
// core
import core.main.ModuleManager;
// sdk
// own
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;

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

    private ProcessingResult checkResponseStatus(
        String uri,
        HttpResponse<String> response
    ) {
        if (!validateInputArgs(uri, response))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle response, some of its values is null.");
            
        try {
            if (response.body() == null)
                return ProcessingResult.error(LogStatus.ERROR, "Response.body from [" + uri + "], is null.");

            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Response status code from [" + uri + "] is [" + response.statusCode() + "].");

            return ProcessingResult.success(LogStatus.INFO, "Successfully checked response status from [" + uri + "].");
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while checking reponse status from [" + uri + "]", e);            
        }
    }

    public ProcessingResult<JsonNode> handle(
        HttpResponse<String> response
    ) {
        String uri = response.uri().toString();

        ProcessingResult checkResponseStatus = checkResponseStatus(response.uri().toString(), response);
        if (!checkResponseStatus.getSuccess())
            return checkResponseStatus;

        try {
            ObjectMapper mapper = ModuleManager.getObjectMapper();            
            JsonNode jsonResponse = mapper.readTree(response.body());

            Boolean success = jsonResponse.get("success").asBoolean();
            LogStatus logStatus = LogStatus.valueOf(jsonResponse.get("logStatus").asText());
            String message = jsonResponse.get("message").asText();            
            String stringStackTrace = jsonResponse.get("stackTrace").asText();            
            JsonNode data = jsonResponse.get("data");
            
            if (success == null || !success) {
                if (stringStackTrace == null)
                    return ProcessingResult.error(logStatus, message, data);
                else
                    return ProcessingResult.error(logStatus, message, new Throwable(stringStackTrace), data);
            }
            
            return ProcessingResult.success(logStatus, message, data);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while parsing reponse from [" + response.uri().toString() + "]", e);
        }
    }        
}
