package io.github.dp3510.infra_plane_integration_sdk.tools.network;
// java
import java.net.http.HttpClient;
// mvn
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.modules.ClientsModule;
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

            HttpClient failedPinnedClient = null;

            HttpClient establishedClient = workingClient;
            if (establishedClient != null) {
                try {
                    ProcessingResult<T> pinnedResult = operation.execute(establishedClient);

                    if (pinnedResult != null && pinnedResult.getSuccess())
                        return pinnedResult;
                }
                catch (Exception e) {
                    ProcessingResult.error(LogStatus.EXCEPTION, "Exception while executing request through established http client.", e);
                }

                failedPinnedClient = establishedClient;
                workingClient = null;
            }

            HttpClient customHttpClient = ModuleManager.getCustomHttpClient();
            HttpClient defaultHttpClient = ModuleManager.getDefaultHttpClient();
            HttpClient trustEveryOneHttpClient = ModuleManager.getTrustEveryOneHttpClient();

            // a missing or unconfigured CLIENTS_MODULE applies the secure defaults:
            // custom+default enabled, the insecure trust-every-one fallback disabled
            ClientsModule clientsModule = ModuleManager.getClientsModule();

            boolean customFallbackEnabled = true;
            boolean defaultFallbackEnabled = true;
            boolean trustEveryOneFallbackEnabled = false;

            if (clientsModule != null && clientsModule.ARE_SET) {
                customFallbackEnabled = clientsModule.CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED;
                defaultFallbackEnabled = clientsModule.DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED;
                trustEveryOneFallbackEnabled = clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED;
            }

            HttpClient[] clients = new HttpClient[3];
            String[] clientNames = new String[3];
            int clientCount = 0;

            if (customFallbackEnabled && customHttpClient != null) {
                clients[clientCount] = customHttpClient;
                clientNames[clientCount] = "CUSTOM_HTTP_CLIENT";
                clientCount++;
            }

            if (defaultFallbackEnabled && defaultHttpClient != null && defaultHttpClient != customHttpClient) {
                clients[clientCount] = defaultHttpClient;
                clientNames[clientCount] = "DEFAULT_HTTP_CLIENT";
                clientCount++;
            }

            if (trustEveryOneFallbackEnabled && trustEveryOneHttpClient != null && trustEveryOneHttpClient != customHttpClient && trustEveryOneHttpClient != defaultHttpClient) {
                clients[clientCount] = trustEveryOneHttpClient;
                clientNames[clientCount] = "TRUST_EVERY_ONE_HTTP_CLIENT";
                clientCount++;
            }

            if (clientCount == 0)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, no HTTP client is available.");

            ProcessingResult<T> operationResult = null;

            for (int i = 0; i < clientCount; i++) {
                if (clients[i] == failedPinnedClient)
                    continue;

                try {
                    operationResult = operation.execute(clients[i]);
                }
                catch (Exception e) {
                    operationResult = ProcessingResult.error(LogStatus.EXCEPTION, "Exception while executing request through " + clientNames[i] + ".", e);
                }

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
