package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane;
// java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;

// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.network.NetworkRequestSenderModule;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders.*;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.recovery.DocumentsRecover;
import io.github.dp3510.infra_plane_integration_sdk.tools.network.HttpClientsFallbackHandler;

public class InfraPlaneAdapter {
    
    private HttpClientsFallbackHandler clientsFallbackHandler;
    private LxSecretStoreInt secretManager;
    private DocumentsRecover documentRecover; // TO FINISH
    private ResponseHandler responseHandler;

    private MainModule mainModule;
    private InfrastructureModule infrastructureModule;

    private AdditionlRequestsBuilder additionalRequestsBuilder;
    private AnyDataRequestsBuilder anyDataRequestsBuilder;
    private OwnedEntitesRequestsBuilder ownedEntitiesRequestsBuilderRequestsBuilder;
    private RequestBodyValidator requestBodyValidator;
    
    private HttpResponse.BodyHandler<String> bodyHandler = HttpResponse.BodyHandlers.ofString();

    public InfraPlaneAdapter() {
        setClient();
        setModule();
        setBuilders();
        setOther();
    }

    private void setClient() {
        clientsFallbackHandler = new HttpClientsFallbackHandler();
    }

    private void setModule() {
        try {
            mainModule = ModuleManager.getMainModule();        
            infrastructureModule = (InfrastructureModule) ModuleManager.getAdditionalModules("infrastructure-module");
            
            secretManager = ModuleManager.getSecretManager();
        }    
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception ", e);
        }
    }

    private void setBuilders() {        
        additionalRequestsBuilder = new AdditionlRequestsBuilder(mainModule, infrastructureModule, secretManager);
        anyDataRequestsBuilder = new AnyDataRequestsBuilder(mainModule, infrastructureModule, secretManager);
        ownedEntitiesRequestsBuilderRequestsBuilder = new OwnedEntitesRequestsBuilder(mainModule, infrastructureModule, secretManager);
        requestBodyValidator = new RequestBodyValidator();
    }

    private void setOther() {
        responseHandler = new ResponseHandler();
        documentRecover = new DocumentsRecover();
    }

    private boolean checkBeforeProcessing(
        String requestFunctionName
    ) {
        try {
            // modules
            if (clientsFallbackHandler == null || !clientsFallbackHandler.existClients()) {
                ProcessingResult.error(LogStatus.ERROR, "Cannot use adapter, no http client is available, requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
            if (responseHandler == null) {
                ProcessingResult.error(LogStatus.ERROR, "Cannot use adapter, variable [responseHandler] is null, requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
            if (mainModule == null) {
                ProcessingResult.error(LogStatus.SECURITY, "Cannot use adapter, variable [mainModule] is null, requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
            if (infrastructureModule == null) {
                ProcessingResult.error(LogStatus.ERROR, "Cannot use adapter, variable [infrastructureModule] is null, " +
                "requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
            if (!infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE) {
                ProcessingResult.error(LogStatus.ERROR, "Cannot use adapter, variable [infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE] is false, " + 
                " requestFunctionName [" + requestFunctionName + "].");
                return false;
            }        
            // creds
            if (secretManager == null) {
                ProcessingResult.error(LogStatus.SECURITY, "Cannot use adapter, secret manager is null, requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
            if (!secretManager.exist("APP_AUTH_CLEAR_KEY")) {
                ProcessingResult.error(LogStatus.SECURITY, "Cannot use adapter, variable [APP_AUTH_CLEAR_KEY] is not present in security manager, " + 
                "requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
            if (!secretManager.exist("APP_ACCESS_TOKEN")) {
                ProcessingResult.error(LogStatus.SECURITY, "Cannot use adapter, variable [APP_ACCESS_TOKEN] is not present in security manager," +
                "requestFunctionName [" + requestFunctionName + "].");
                return false;
            }        

            return true;
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while checking all required vars by adapter", e);
            return false;
        }
    }

    private ProcessingResult<JsonNode> sendRequest(
        ProcessingResult<HttpRequest> requestBuildResult
    ) {
        if (requestBuildResult == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot send http request, request build result is null.");
        if (!requestBuildResult.getSuccess())
            return ProcessingResult.error(requestBuildResult.getLogStatus(), requestBuildResult.getMessage());
        if (requestBuildResult.getData() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot send http request, request is null.");

        ProcessingResult<HttpResponse<String>> responseResult = clientsFallbackHandler.executeWithFallback(new HttpClientsFallbackHandler.ClientOperationInt<HttpResponse<String>>() {
            @Override
            public ProcessingResult<HttpResponse<String>> execute(HttpClient client) {
                return new NetworkRequestSenderModule(client).trySend(requestBuildResult.getData(), bodyHandler);
            }
        });
        if (responseResult == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle http response, response result is null.");
        if (!responseResult.getSuccess())
            return ProcessingResult.error(responseResult.getLogStatus(), responseResult.getMessage());
        if (responseResult.getData() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot handle http response, response is null.");

        return responseHandler.handle(responseResult.getData());
    }

    private ProcessingResult<Boolean> validateRequestBody(JsonNode body, String argumentName) {
        ProcessingResult<String> validation = requestBodyValidator.validate(body, argumentName);
        if (!validation.getSuccess())
            return ProcessingResult.error(validation.getLogStatus(), validation.getMessage());

        return ProcessingResult.success(LogStatus.INFO, "Request body [" + argumentName + "] is valid.", true);
    }

    public boolean validateInputArgs(
        Object[] args,
        String requestFunctionName
    ) {
        
        if (args == null) {
            ProcessingResult.error(LogStatus.ERROR, "There is no input args, variable [args] is null, requestFunctionName [" + requestFunctionName + "].");
            return false;
        }
        if (args.length == 0) {
            ProcessingResult.error(LogStatus.ERROR, "There is no input args, variable [args.length] is equal to 0, requestFunctionName [" + requestFunctionName + "].");
            return false;
        }
        
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null) {
                ProcessingResult.error(LogStatus.ERROR, "Argument [" + i + "], from variable [args] array is null, requestFunctionName [" + requestFunctionName + "].");
                return false;
            }
        }
        return true;
    }

    // ANY DATA

    public ProcessingResult<JsonNode> existDocById(
        JsonNode id,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("existDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = id;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "existDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");

        ProcessingResult<Boolean> bodyValidation = validateRequestBody(id, "id");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.checkExistanceById(id, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> existDocsById(
        JsonNode ids,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("existDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = ids;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "existDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");

        ProcessingResult<Boolean> bodyValidation = validateRequestBody(ids, "ids");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.checkExistanceManyById(ids, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> fetchDocById(
        JsonNode id,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("fetchDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = id;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "fetchDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(id, "id");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.fetchById(id, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> fetchDocsById(
        JsonNode ids,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("fetchDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = ids;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "fetchDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(ids, "ids");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.fetchManyById(ids, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> fetchIdsByTimeRange(
        JsonNode request,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("fetchIdsByTimeRange"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = request;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "fetchIdsByTimeRange"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");

        ProcessingResult<Boolean> bodyValidation = validateRequestBody(request, "request");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.fetchIdsByTimeRange(request, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> fetchDocsByTimeRange(
        JsonNode request,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("fetchDocsByTimeRange"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = request;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "fetchDocsByTimeRange"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");

        ProcessingResult<Boolean> bodyValidation = validateRequestBody(request, "request");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.fetchDocsByTimeRange(request, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> placeDoc(
        JsonNode document,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("placeDoc"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = document;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "placeDoc"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(document, "document");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.place(document, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> placeDocs(
        JsonNode documents,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("placeDocs"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = documents;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "placeDocs"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(documents, "documents");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.placeMany(documents, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> replaceDocById(
        JsonNode document,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("replaceDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = document;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "replaceDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(document, "document");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.replaceById(document, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> replaceDocsById(
        JsonNode documents,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("replaceDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = documents;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "replaceDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(documents, "documents");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.replaceManyById(documents, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> removeDocById(
        JsonNode id,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("removeDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = id;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "removeDocById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(id, "id");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.removeById(id, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> removeDocsById(
        JsonNode ids,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkBeforeProcessing("removeDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = ids;
        args[1] = dataBaseName;
        args[2] = collectionName;

        if (!validateInputArgs(args, "removeDocsById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        ProcessingResult<Boolean> bodyValidation = validateRequestBody(ids, "ids");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = anyDataRequestsBuilder.removeManyById(ids, dataBaseName, collectionName);
        return sendRequest(requestBuildResult);
    }

    // OWNED ENTITIES
    
    public ProcessingResult<JsonNode> fetchOwnedConfigById(
        String id
    ) {
        if (!checkBeforeProcessing("fetchOwnedConfigById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[1];
        args[0] = id;
        
        if (!validateInputArgs(args, "fetchOwnedConfigById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        // processing
        ProcessingResult<HttpRequest> requestBuildResult = ownedEntitiesRequestsBuilderRequestsBuilder.fetchOwnedConfigById(id);
        return sendRequest(requestBuildResult);
    }
    
    public ProcessingResult<JsonNode> fetchOwnedConfigById() {
        if (!checkBeforeProcessing("fetchOwnedConfigById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        if (!infrastructureModule.HAS_REMOTE_CONFIG)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, variable [infrastructureModule.HAS_REMOTE_CONFIG] is false.");

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = 
        ownedEntitiesRequestsBuilderRequestsBuilder.fetchOwnedConfigById(infrastructureModule.REMOTE_CONFIG_NAME);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> fetchOwnedReportById(
        String id
    ) {
        if (!checkBeforeProcessing("fetchOwnedReportById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[1];
        args[0] = id;
        
        if (!validateInputArgs(args, "fetchOwnedReportById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        // processing
        ProcessingResult<HttpRequest> requestBuildResult = ownedEntitiesRequestsBuilderRequestsBuilder.fetchOwnedServiceReportById(id);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> fetchOwnedReportById(
    ) {
        if (!checkBeforeProcessing("fetchOwnedReportById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        if (!infrastructureModule.HAS_REMOTE_SERVICE_REPORT)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, variable [infrastructureModule.HAS_REMOTE_SERVICE_REPORT] is false.");

        // processing
        ProcessingResult<HttpRequest> requestBuildResult = 
        ownedEntitiesRequestsBuilderRequestsBuilder.fetchOwnedServiceReportById(infrastructureModule.REMOTE_SERVICE_REPORT_NAME);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> replaceOwnedReportContentById(
        String id,
        JsonNode content
    ) {
        if (!checkBeforeProcessing("replaceOwnedReportContentById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[2];
        args[0] = id;
        args[1] = content;

        if (!validateInputArgs(args, "replaceOwnedReportContentById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");

        ProcessingResult<Boolean> bodyValidation = validateRequestBody(content, "content");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());
        
        // processing
        ProcessingResult<HttpRequest> requestBuildResult = ownedEntitiesRequestsBuilderRequestsBuilder.replaceOwnedServiceReportContentById(id, content);
        return sendRequest(requestBuildResult);
    }

    public ProcessingResult<JsonNode> replaceOwnedReportContentById(
        JsonNode content
    ) {
        if (!checkBeforeProcessing("replaceOwnedReportContentById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[1];
        args[0] = content;

        if (!validateInputArgs(args, "replaceOwnedReportContentById"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        if (!infrastructureModule.HAS_REMOTE_SERVICE_REPORT)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, variable [infrastructureModule.HAS_REMOTE_SERVICE_REPORT] is false.");

        ProcessingResult<Boolean> bodyValidation = validateRequestBody(content, "content");
        if (!bodyValidation.getSuccess())
            return ProcessingResult.error(bodyValidation.getLogStatus(), bodyValidation.getMessage());

        ProcessingResult<HttpRequest> requestBuildResult =
        ownedEntitiesRequestsBuilderRequestsBuilder.replaceOwnedServiceReportContentById(infrastructureModule.REMOTE_SERVICE_REPORT_NAME, content);
        return sendRequest(requestBuildResult);
    }

    // ADDITIONAL

    public ProcessingResult<Boolean> approveAccessToEndPoint(
        String tokenId,
        String tokenOwner,
        String endPoint
    ) {
        if (!checkBeforeProcessing("approveAccessToEndPoint"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.");

        // input args validation
        Object[] args = new Object[3];
        args[0] = tokenId;
        args[1] = tokenOwner;
        args[2] = endPoint;

        if (!validateInputArgs(args, "approveAccessToEndPoint"))
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request, wrong values of input args.");
        
        // processing
        ProcessingResult<HttpRequest> requestBuilResult = additionalRequestsBuilder.approveAccessToEndPoint(tokenId, tokenOwner, endPoint);
        ProcessingResult<JsonNode> result = sendRequest(requestBuilResult);

        if (result == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot approve access to endpoint [" + endPoint + "], response result is null.");
        if (!result.getSuccess())
            return ProcessingResult.error(result.getLogStatus(), result.getMessage());
        if (result.getData() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot approve access to endpoint [" + endPoint + "], response data is null.");

        boolean data = result.getData().asBoolean();

        if (data)
            return ProcessingResult.success(LogStatus.SECURITY, "Successfully approved access to endpoint [" + endPoint + "],\n" +
            "\t\t\t\t\t\ttokenId [" + tokenId + "],\n" +
            "\t\t\t\t\t\ttokenOwner [" + tokenOwner + "],",
            true);
        else
            return ProcessingResult.error(LogStatus.SECURITY, "Failed to approve access to endpoint [" + endPoint + "],\n" +
            "\t\t\t\t\t\ttokenId [" + tokenId + "],\n" +
            "\t\t\t\t\t\ttokenOwner [" + tokenOwner + "],",
            true);
    }
}
