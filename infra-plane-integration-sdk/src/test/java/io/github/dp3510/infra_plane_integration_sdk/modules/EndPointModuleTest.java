package io.github.dp3510.infra_plane_integration_sdk.modules;
// java
// mvn
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
// own

public class EndPointModuleTest {

    @Test
    void rootEndPointIsInfraPlane() {
        assertEquals("/infra-plane", EndPointModule.ROOT_END_POINT);
    }

    @Test
    void configsEndpointsAreStable() {
        assertEquals("/configs", EndPointModule.CONFIGS_ROOT_END_POINT);
        assertEquals("/fetch-owned-by-id", EndPointModule.CONFIGS_FETCH_OWNED_BY_ID_END_POINT);
    }

    @Test
    void tokensEndpointsAreStable() {
        assertEquals("/tokens", EndPointModule.TOKENS_ROOT_ENDPOINT);
        assertEquals("/approve-access-to-end-point", EndPointModule.TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT);
    }

    @Test
    void serviceReportsEndpointsAreStable() {
        assertEquals("/service-reports", EndPointModule.SERVICE_REPORTS_ROOT_END_POINT);
        assertEquals("/fetch-owned-by-id", EndPointModule.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT);
        assertEquals("/replace-content-by-id", EndPointModule.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT);
    }

    @Test
    void universalEndpointsAreStable() {
        assertEquals("/universal", EndPointModule.UNIVERSAL_ROOT_ENDPOINT);
        assertEquals("/exist-by-id", EndPointModule.UNIVERSAL_EXIST_BY_ID_END_POINT);
        assertEquals("/exist-many-by-id", EndPointModule.UNIVERSAL_EXIST_MANY_BY_ID_END_POINT);
        assertEquals("/fetch-by-id", EndPointModule.UNIVERSAL_FETCH_BY_ID_END_POINT);
        assertEquals("/fetch-many-by-id", EndPointModule.UNIVERSAL_FETCH_MANY_BY_ID_END_POINT);
        assertEquals("/place", EndPointModule.UNIVERSAL_PLACE_END_POINT);
        assertEquals("/place-many", EndPointModule.UNIVERSAL_PLACE_MANY_END_POINT);
        assertEquals("/replace-by-id", EndPointModule.UNIVERSAL_REPLACE_BY_ID_END_POINT);
        assertEquals("/replace-many-by-id", EndPointModule.UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT);
        assertEquals("/remove-by-id", EndPointModule.UNIVERSAL_REMOVE_BY_ID_END_POINT);
        assertEquals("/remove-many-by-id", EndPointModule.UNIVERSAL_REMOVE_MANY_BY_ID_END_POINT);
    }

    @Test
    void universalBinaryEndpointsAreStable() {
        // pins the approved infra-plane GridFS surface 1:1 — the constants
        // must match infra-plane's EndPointModule exactly
        assertEquals("/fetch-binary", EndPointModule.UNIVERSAL_FETCH_BINARY_END_POINT);
        assertEquals("/fetch-binary-metadata", EndPointModule.UNIVERSAL_FETCH_BINARY_METADATA_END_POINT);
        assertEquals("/exist-binary-by-id", EndPointModule.UNIVERSAL_EXIST_BINARY_BY_ID_END_POINT);
        assertEquals("/place-binary", EndPointModule.UNIVERSAL_PLACE_BINARY_END_POINT);
        assertEquals("/remove-binary", EndPointModule.UNIVERSAL_REMOVE_BINARY_END_POINT);
    }

    @Test
    void universalJsonExtensionEndpointsAreStable() {
        assertEquals("/upsert-by-id", EndPointModule.UNIVERSAL_UPSERT_BY_ID_END_POINT);
        assertEquals("/increment-field", EndPointModule.UNIVERSAL_INCREMENT_FIELD_END_POINT);
        assertEquals("/create-collection", EndPointModule.UNIVERSAL_CREATE_COLLECTION_END_POINT);
    }
}
