package infra_plane_integration_sdk.tools.parsers;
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

public class ResponseParser {
    
    public ResponseParser() {
        ModuleManager.addAdditionalModules("infra-plane-response-parser", this);
    }

    private ProcessingResult validateInputArgs(
        String url,
        HttpResponse<String> response
    ) {
        if (url == null || url.isEmpty() || url.isBlank()) {
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, variable [url] is null, empty or blank.");
        }
        if (response == null) {
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, variable response is null.");
        }

        return ProcessingResult.success(LogStatus.INFO, "All input args were successfully validated.");
    }

    private ProcessingResult checkResponseStatus(
        String url,
        HttpResponse<String> response
    ) {
        ProcessingResult<Boolean> validateInputArgsResult = validateInputArgs(url, response);
        if (!validateInputArgsResult.getData())
            return validateInputArgsResult;
            
        try {        

            if (response.body() == null)
                return ProcessingResult.error(LogStatus.ERROR, "Response.body from [" + url + "], is null.");

            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Response status code from [" + url + "] is [" + response.statusCode() + "].");


            return ProcessingResult.success(LogStatus.INFO, "Successfully checked response status from [" + url + "].");
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while checking reponse status from [" + url + "]", e);            
        }
    }

    public ProcessingResult<JsonNode> parse(
        String url,
        HttpResponse<String> response
    ) {
        ProcessingResult checkResponseStatus = checkResponseStatus(url, response);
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
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while parsing reponse from [" + url + "]", e);
        }
    }

}
