package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;

public class RequestBodyValidator {

    public ProcessingResult<String> validate(
        JsonNode body,
        String argumentName
    ) {
        if (body == null) 
            return ProcessingResult.error(LogStatus.WARNING, "Variable [" + argumentName + "] is null, request was not sent.");
        if (body.isNull() || body.isMissingNode())
            return ProcessingResult.error(LogStatus.WARNING, "Variable [" + argumentName + "] is empty, request was not sent.");

        // isEmpty() is true for every scalar node, so only containers and text are checked for emptiness
        if ((body.isContainer() && body.isEmpty()) || (body.isString() && body.asString().isEmpty()))
            return ProcessingResult.error(LogStatus.WARNING, "Variable [" + argumentName + "] is empty, request was not sent.");

        return ProcessingResult.success(LogStatus.INFO, "Request body is valid.");
    }
}
