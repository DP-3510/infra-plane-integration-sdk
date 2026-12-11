package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.List;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.recovery.DocumentsRecover;

public class DocumentsRecoverTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final DocumentsRecover documentsRecover = new DocumentsRecover();

    @Test
    void extractsTopLevelId() {
        JsonNode body = this.mapper.readTree("{\"_id\":\"doc-1\",\"name\":\"first\"}");

        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(body);

        assertTrue(result.getSuccess());
        assertTrue(result.getData().contains("doc-1"));
    }

    @Test
    void traversesNestedObjectsAndArrays() {
        String json = "{"
            + "\"_id\":\"root-id\","
            + "\"items\":["
            + "{\"_id\":\"item-1\",\"tags\":[\"a\",\"b\"]},"
            + "{\"_id\":\"item-2\",\"nested\":{\"_id\":\"deep-id\"}}"
            + "],"
            + "\"meta\":{\"_id\":\"meta-id\"}"
            + "}";
        JsonNode body = this.mapper.readTree(json);

        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(body);

        assertTrue(result.getSuccess());
        List<String> ids = result.getData();
        assertTrue(ids.contains("root-id"));
        assertTrue(ids.contains("item-1"));
        assertTrue(ids.contains("item-2"));
        assertTrue(ids.contains("deep-id"));
        assertTrue(ids.contains("meta-id"));
        assertTrue(ids.contains("a"));
        assertTrue(ids.contains("b"));
    }

    @Test
    void nullBodyIsRejected() {
        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(null);

        assertFalse(result.getSuccess());
    }

    @Test
    void bodyWithoutIdsReturnsEmptyList() {
        JsonNode body = this.mapper.readTree("{\"name\":\"no-ids\",\"count\":3}");

        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(body);

        assertTrue(result.getSuccess());
        assertTrue(result.getData().isEmpty());
    }
}
