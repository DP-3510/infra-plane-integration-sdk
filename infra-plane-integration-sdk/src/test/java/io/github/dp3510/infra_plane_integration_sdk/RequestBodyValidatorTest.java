package io.github.dp3510.infra_plane_integration_sdk;
// java
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.NullNode;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders.RequestBodyValidator;

public class RequestBodyValidatorTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final RequestBodyValidator validator = new RequestBodyValidator();

    @Test
    void nullBodyIsRejected() {
        ProcessingResult<String> result = this.validator.validate(null, "body");

        assertFalse(result.getSuccess());
    }

    @Test
    void missingNodeIsRejected() {
        JsonNode missing = this.mapper.missingNode();

        ProcessingResult<String> result = this.validator.validate(missing, "body");

        assertFalse(result.getSuccess());
    }

    @Test
    void nullNodeIsRejected() {
        JsonNode nullNode = NullNode.getInstance();

        ProcessingResult<String> result = this.validator.validate(nullNode, "body");

        assertFalse(result.getSuccess());
    }

    @Test
    void emptyObjectIsRejected() {
        JsonNode body = this.mapper.createObjectNode();

        ProcessingResult<String> result = this.validator.validate(body, "body");

        assertFalse(result.getSuccess());
    }

    @Test
    void emptyArrayIsRejected() {
        JsonNode body = this.mapper.createArrayNode();

        ProcessingResult<String> result = this.validator.validate(body, "body");

        assertFalse(result.getSuccess());
    }

    @Test
    void emptyStringIsRejected() {
        JsonNode body = this.mapper.stringNode("");

        ProcessingResult<String> result = this.validator.validate(body, "body");

        assertFalse(result.getSuccess());
    }

    @Test
    void populatedObjectIsAccepted() {
        JsonNode body = this.mapper.createObjectNode().put("test", "value");

        ProcessingResult<String> result = this.validator.validate(body, "body");

        assertTrue(result.getSuccess());
    }

    @Test
    void nonEmptyStringIsAccepted() {
        JsonNode body = this.mapper.stringNode("value");

        ProcessingResult<String> result = this.validator.validate(body, "body");

        assertTrue(result.getSuccess());
    }

    @Test
    void numericScalarIsAccepted() {
        JsonNode body = this.mapper.getNodeFactory().numberNode(42);

        ProcessingResult<String> result = this.validator.validate(body, "body");

        assertTrue(result.getSuccess());
    }
}
