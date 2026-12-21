package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.io.InputStream;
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

    // binary artifact id — the caller-facing GridFS artifact id carried as a
    // query parameter on every *-binary endpoint; must be present and
    // non-blank (emptiness is checked here because String args bypass the
    // JsonNode validator)
    public ProcessingResult<String> validateArtifactId(
        String artifactId,
        String argumentName
    ) {
        if (artifactId == null || artifactId.isBlank())
            return ProcessingResult.error(LogStatus.WARNING, "Variable [" + argumentName + "] is null or blank, request was not sent.");

        return ProcessingResult.success(LogStatus.INFO, "Artifact id is valid.");
    }

    // streaming binary payload — an InputStream cannot be size-checked
    // without consuming it, so validation is presence-only; the wire
    // encoding stays O(chunk) because the request publisher streams it
    public ProcessingResult<String> validateBinaryStream(
        InputStream content,
        String argumentName
    ) {
        if (content == null)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [" + argumentName + "] is null, request was not sent.");

        return ProcessingResult.success(LogStatus.INFO, "Binary stream is present.");
    }

    // buffered binary payload (byte[] convenience path) — rejects null and
    // zero-length bodies before they reach the request builder
    public ProcessingResult<String> validateBinaryBytes(
        byte[] content,
        String argumentName
    ) {
        if (content == null || content.length == 0)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [" + argumentName + "] is null or empty, request was not sent.");

        return ProcessingResult.success(LogStatus.INFO, "Binary payload is valid.");
    }
}
