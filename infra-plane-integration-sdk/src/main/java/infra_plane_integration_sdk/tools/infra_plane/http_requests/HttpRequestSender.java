package infra_plane_integration_sdk.tools.infra_plane.http_requests;
// java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.io.IOException;
// mvn
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// sdk
// own

public class HttpRequestSender {
    
    private HttpClient client;
    private int maxAttempts = 5;
    
    public HttpRequestSender(
        HttpClient client
    ) {
        this.client = client;
    }    

    public HttpRequestSender(
        HttpClient client,
        int maxAttempts
    ) {
        this.client = client;
        this.maxAttempts = maxAttempts;
    }

    private boolean checkBeforeProcessing(
        String uri,
        HttpRequest request
    ) {
        if (uri == null) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot send http request, variable [uri] is null.");
            return false;
        }
        if (client == null) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot send http request, variable [client] is null.");
            return false;
        }
        if (request == null) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot send http request, variable [request] is null.");
            return false;
        }        
        if (maxAttempts == 0) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot send http request, variable [maxAttempts] is equal to 0.");
            return false;
        }

        return true;
    }

    public ProcessingResult<HttpResponse<String>> trySend(
        HttpRequest request
    ) {
        String uri = request.uri().toString();
        if (!checkBeforeProcessing(uri, request))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot processing, validations are not passed.");

        for (int i = 0; i < maxAttempts; i++) {
            try {
                HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
                return ProcessingResult.success(LogStatus.INFO, "Made http request with out any exceptions, for uri [" + uri + "].", response);
            }
            catch (IOException e) {
                ProcessingResult.error(LogStatus.EXCEPTION, "I/O Exception for uri [" + uri + "]", e);
                ProcessingResult.error(LogStatus.MESSAGE, "Retyring to send http request, left attempts [" + (maxAttempts-i) + "].");
                continue;
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return ProcessingResult.error(LogStatus.EXCEPTION, "Interrupt exception for uri [" + uri + "]", e);
            }
        }
        return ProcessingResult.error(LogStatus.ERROR, "Out of attempts, failed send http request for uri [" + uri + "].");
    }
}
