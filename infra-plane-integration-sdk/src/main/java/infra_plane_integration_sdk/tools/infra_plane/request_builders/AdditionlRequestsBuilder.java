package infra_plane_integration_sdk.tools.infra_plane.request_builders;
// java
import java.net.http.HttpRequest;
import java.net.URI;
// mvn
// core
import core.configs.MainConfigurations;
import core.main.ModuleManager;
import core.secrets.SecretManager;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own
import infra_plane_integration_sdk.configs.EndPointConfigurations;
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class AdditionlRequestsBuilder {
    
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private SecretManager secretManager;

    public AdditionlRequestsBuilder(
        MainConfigurations mainConfigurations,
        InfrastructureConfigurations infrastructureConfigurations,
        SecretManager secretManager
    ) {
        this.secretManager = ModuleManager.getSecretManager();
        
        this.mainConfigurations = ModuleManager.getMainConfigurations();
        this.infrastructureConfigurations = (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");
    }

    public ProcessingResult<HttpRequest> approveAccessToEndPoint(
        String tokenId, 
        String tokenOwner,
        String endPoint
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.TOKENS_ROOT_ENDPOINT +
        EndPointConfigurations.TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT +
        "?endPoint=" + endPoint;

        try {
            
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .header("Token-Owner", tokenId) // Token-Owner : requestMakerId service that requirested current service
                .header("Id", tokenOwner) // clear token id
                .GET()
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

}
