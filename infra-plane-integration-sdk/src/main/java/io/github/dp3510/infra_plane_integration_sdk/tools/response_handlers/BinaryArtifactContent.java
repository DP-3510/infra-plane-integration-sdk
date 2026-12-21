package io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers;
// java
import java.io.InputStream;
// mvn
// core
// own

// streamed payload of a successful GET /infra-plane/universal/fetch-binary:
// the open response InputStream (the caller MUST close it), the declared
// content length (-1 when the server did not send Content-Length) and the
// stored content type (null when absent). Carries no buffered payload —
// RAM stays O(chunk) end to end
public class BinaryArtifactContent {

    // VARIABLES
    private final InputStream content;
    private final long contentLength;
    private final String contentType;

    // CONSTRUCTORS
    public BinaryArtifactContent(
        InputStream content,
        long contentLength,
        String contentType
    ) {
        this.content = content;
        this.contentLength = contentLength;
        this.contentType = contentType;
    }

    // GETTERS & SETTERS
    public InputStream getContent() { return this.content; }
    public long getContentLength() { return this.contentLength; }
    public String getContentType() { return this.contentType; }
}
