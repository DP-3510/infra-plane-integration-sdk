package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.net.http.HttpRequest;
// mvn
// core
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.EndPointModule;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public class AdditionlRequestsBuilder extends BaseRequestsBuilder {

    // CONSTRUCTORS
    public AdditionlRequestsBuilder(
        MainModule mainModule,
        InfrastructureModule infrastructureModule,
        LxSecretStoreInt secretManager
    ) {
        super(
            mainModule,
            infrastructureModule,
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
                EndPointModule.ROOT_END_POINT +
                EndPointModule.TOKENS_ROOT_ENDPOINT +
                EndPointModule.TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT +
                "?endPoint=" + encodeQueryParam(endPoint)
            );

            ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

            if (!builderResult.getSuccess())
                return ProcessingResult.error(builderResult.getLogStatus(), builderResult.getMessage());

            if (builderResult.getData() == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], request builder is null.");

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
