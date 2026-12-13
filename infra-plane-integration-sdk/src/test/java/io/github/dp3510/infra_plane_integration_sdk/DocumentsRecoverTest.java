package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.List;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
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
        assertEquals(5, ids.size());
        assertTrue(ids.contains("root-id"));
        assertTrue(ids.contains("item-1"));
        assertTrue(ids.contains("item-2"));
        assertTrue(ids.contains("deep-id"));
        assertTrue(ids.contains("meta-id"));
    }

    @Test
    void ignoresScalarArrayElementsAndNonIdFields() {
        String json = "{"
            + "\"name\":\"plain\","
            + "\"values\":[1,\"two\",true,null],"
            + "\"id\":\"not-a-document-id\","
            + "\"nested\":{\"id\":\"still-not-a-document-id\",\"count\":7}"
            + "}";
        JsonNode body = this.mapper.readTree(json);

        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(body);

        assertTrue(result.getSuccess());
        assertTrue(result.getData().isEmpty());
    }

    @Test
    void collectsOnlyIdsInsideArraysOfObjects() {
        String json = "{\"documents\":[{\"_id\":\"doc-1\"},{\"_id\":\"doc-1\"},{\"_id\":\"doc-2\",\"payload\":{\"_id\":\"sub-1\"}}]}";
        JsonNode body = this.mapper.readTree(json);

        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(body);

        assertTrue(result.getSuccess());
        List<String> ids = result.getData();
        assertEquals(3, ids.size());
        assertTrue(ids.contains("doc-1"));
        assertTrue(ids.contains("doc-2"));
        assertTrue(ids.contains("sub-1"));
    }

    @Test
    void deepNestingDoesNotOverflowStack() {
        int depth = 10000;
        ObjectNode root = this.mapper.createObjectNode();
        ObjectNode current = root;

        for (int i = 0; i < depth; i++) {
            ObjectNode next = this.mapper.createObjectNode();
            current.set("nested", next);
            current = next;
        }

        current.put("_id", "deepest-id");

        ProcessingResult<List<String>> result = this.documentsRecover.extractIdsFromBodyRequest(root);

        assertTrue(result.getSuccess());
        assertEquals(1, result.getData().size());
        assertTrue(result.getData().contains("deepest-id"));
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
