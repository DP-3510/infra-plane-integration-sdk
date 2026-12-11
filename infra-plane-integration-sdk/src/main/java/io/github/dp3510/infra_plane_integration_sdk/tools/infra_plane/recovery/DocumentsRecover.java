package io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.recovery;
// java
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// sdk
// own

public class DocumentsRecover {

    public DocumentsRecover(
        
    ) {

    }

    public boolean validateInputArgs(
        JsonNode requestBody
    ) {
        if (requestBody == null) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot proceed with documents recovery, variable [requestBody] is null.");
            return false;
        }

        return true;
    }

    public ProcessingResult<List<String>> extractIdsFromBodyRequest(
        JsonNode requestBody
    ) {
        if (!validateInputArgs(requestBody))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed with documents recovery, wrong input args.");

        try {
            List<String> ids = new ArrayList<>();
            collectIds(requestBody, ids);

            return ProcessingResult.success(LogStatus.INFO, "Successfully extracted ids from body request.", ids);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Failed extract ids from body request", e);
        }
    }

    private void collectIds(
        JsonNode node,
        List<String> ids
    ) {
        if (node == null || node.isNull() || node.isMissingNode())
            return;

        if (node.isObject()) {
            JsonNode id = node.get("_id");

            if (id != null && !id.isNull() && !id.isMissingNode())
                ids.add(id.asString());

            Iterator<JsonNode> children = node.values().iterator();

            while (children.hasNext())
                collectIds(children.next(), ids);
        }
        else if (node.isArray()) {
            Iterator<JsonNode> elements = node.values().iterator();

            while (elements.hasNext()) {
                JsonNode element = elements.next();

                if (element.isValueNode() && !element.isNull())
                    ids.add(element.asString());
                else
                    collectIds(element, ids);
            }
        }
    }

    // TO FINISH

}