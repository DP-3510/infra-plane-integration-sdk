package io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders;
// java
import java.net.http.HttpRequest;
// mvn
// core
import io.github.dp3510.core.configs.MainConfigurations;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class AdditionlRequestsBuilder extends BaseRequestsBuilder {

    // CONSTRUCTORS
    public AdditionlRequestsBuilder(
        MainConfigurations mainConfigurations,
        InfrastructureConfigurations infrastructureConfigurations,
        SecretManager secretManager
    ) {
        super(
            mainConfigurations,
            infrastructureConfigurations,
            secretManager
        );
    }

    public ProcessingResult<HttpRequest> approveAccessToEndPoint(
        String tokenId,
        String tokenOwner,
        String endPoint
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.TOKENS_ROOT_ENDPOINT +
                EndPointConfigurations.TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT +
                "?endPoint=" + encodeQueryParam(endPoint)
            );

            ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

            if (!builderResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build http request for uri [" + uri + "].");

            // Token-Owner : service that owns the token, Id : clear token id
            return buildRequest(
                uri,
                builderResult.getData(),
                "GET",
                null,
                new String[]{"Token-Owner", "Id"},
                new String[]{tokenOwner, tokenId}
            );
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

}
