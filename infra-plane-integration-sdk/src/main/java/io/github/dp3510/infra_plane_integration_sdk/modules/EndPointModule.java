package io.github.dp3510.infra_plane_integration_sdk.modules;

public class EndPointModule {

    // END POINTS
    public static final String ROOT_END_POINT = "/infra-plane";

        // CONFIGS
    public static final String CONFIGS_ROOT_END_POINT = "/configs";
                // READ
    public static final String CONFIGS_FETCH_OWNED_BY_ID_END_POINT = "/fetch-owned-by-id";

        // TOKENS
    public static final String TOKENS_ROOT_ENDPOINT = "/tokens";
                // READ
    public static final String TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT = "/approve-access-to-end-point";

        // SERVICE REPORTS
    public static final String SERVICE_REPORTS_ROOT_END_POINT = "/service-reports";
            // GET
    public static final String SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT = "/fetch-owned-by-id";
            // WRITE
    public static final String SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT = "/replace-content-by-id";

        // UNIVERSAL
    public static final String UNIVERSAL_ROOT_ENDPOINT = "/universal";
        // GET
    public static final String UNIVERSAL_EXIST_BY_ID_END_POINT = "/exist-by-id";
    public static final String UNIVERSAL_EXIST_MANY_BY_ID_END_POINT = "/exist-many-by-id"; // new

    public static final String UNIVERSAL_FETCH_BY_ID_END_POINT = "/fetch-by-id";
    public static final String UNIVERSAL_FETCH_MANY_BY_ID_END_POINT = "/fetch-many-by-id"; // new
    public static final String UNIVERSAL_FETCH_IDS_BY_TIME_RANGE_END_POINT = "/fetch-ids-by-time-range"; // new
    public static final String UNIVERSAL_FETCH_DOCS_BY_TIME_RANGE_END_POINT = "/fetch-docs-by-time-range"; // new
        // WRITE
    public static final String UNIVERSAL_PLACE_END_POINT = "/place";
    public static final String UNIVERSAL_PLACE_MANY_END_POINT = "/place-many"; // new

    public static final String UNIVERSAL_REPLACE_BY_ID_END_POINT = "/replace-by-id";
    public static final String UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT = "/replace-many-by-id"; // new
        // DELETE
    public static final String UNIVERSAL_REMOVE_BY_ID_END_POINT = "/remove-by-id";
    public static final String UNIVERSAL_REMOVE_MANY_BY_ID_END_POINT = "/remove-many-by-id"; // new
}
