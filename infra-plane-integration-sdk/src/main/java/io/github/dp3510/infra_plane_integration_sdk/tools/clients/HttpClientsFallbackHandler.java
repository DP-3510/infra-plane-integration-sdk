package io.github.dp3510.infra_plane_integration_sdk.tools.clients;
// java
import java.net.http.HttpClient;
// mvn
// core
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

public class HttpClientsFallbackHandler {

    public interface ClientOperationInt<T> {
        ProcessingResult<T> execute(HttpClient client);
    }

    private volatile HttpClient workingClient;

    public boolean existClients() {
        return ModuleManager.getCustomHttpClient() != null
            || ModuleManager.getDefaultHttpClient() != null
            || ModuleManager.getTrustEveryOneHttpClient() != null;
    }

    public <T> ProcessingResult<T> executeWithFallback(
        ClientOperationInt<T> operation
    ) {
        try {
            if (operation == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, variable [operation] is null.");

            HttpClient establishedClient = workingClient;
            if (establishedClient != null)
                return operation.execute(establishedClient);

            HttpClient customHttpClient = ModuleManager.getCustomHttpClient();
            HttpClient defaultHttpClient = ModuleManager.getDefaultHttpClient();
            HttpClient trustEveryOneHttpClient = ModuleManager.getTrustEveryOneHttpClient();

            HttpClient[] clients = new HttpClient[3];
            String[] clientNames = new String[3];
            int clientCount = 0;

            if (customHttpClient != null) {
                clients[clientCount] = customHttpClient;
                clientNames[clientCount] = "CUSTOM_HTTP_CLIENT";
                clientCount++;
            }

            if (defaultHttpClient != null && defaultHttpClient != customHttpClient) {
                clients[clientCount] = defaultHttpClient;
                clientNames[clientCount] = "DEFAULT_HTTP_CLIENT";
                clientCount++;
            }

            if (trustEveryOneHttpClient != null && trustEveryOneHttpClient != customHttpClient && trustEveryOneHttpClient != defaultHttpClient) {
                clients[clientCount] = trustEveryOneHttpClient;
                clientNames[clientCount] = "TRUST_EVERY_ONE_HTTP_CLIENT";
                clientCount++;
            }

            if (clientCount == 0)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, no HTTP client is available.");

            ProcessingResult<T> operationResult = null;

            for (int i = 0; i < clientCount; i++) {
                operationResult = operation.execute(clients[i]);

                if (operationResult != null && operationResult.getSuccess()) {
                    workingClient = clients[i];

                    if ("TRUST_EVERY_ONE_HTTP_CLIENT".equals(clientNames[i]))
                        ProcessingResult.success(LogStatus.SECURITY, "Request was executed through the insecure TRUST_EVERY_ONE_HTTP_CLIENT fallback.", true);

                    return operationResult;
                }
            }

            if (operationResult != null)
                return operationResult;

            return ProcessingResult.error(LogStatus.ERROR, "Request failed through every available HTTP client.");
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while executing request through http clients fallback.", e);
        }
    }
}
