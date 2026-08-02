package infra_plane_integration_sdk.builders.env.configurations;
// java
// mvn
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.tools.Parse;
// own
import infra_plane_integration_sdk.configs.EndPointConfigurations;

public class EndPointConfigurationsBuilder {
    
    private EndPointConfigurations tryToBuild() {
        // root
        ProcessingResult<String> infrastructureRootEndPointResult = 
        Parse.toString("INFRASTRUCTURE_ROOT_END_POINT", System.getenv("INFRASTRUCTURE_ROOT_END_POINT"));
        
        // configs
        ProcessingResult<String> configsRootEndPointResult = 
        Parse.toString("CONFIGS_ROOT_END_POINT", System.getenv("CONFIGS_ROOT_END_POINT"));
        
        ProcessingResult<String> fetchOwnedConfigByIdResult = 
        Parse.toString("FETCH_OWNED_CONFIG_BY_ID_END_POINT", System.getenv("FETCH_OWNED_CONFIG_BY_ID_END_POINT"));
        ProcessingResult<String> fetchOwnedConfigsListResult = 
        Parse.toString("FETCH_OWNED_CONFIGS_LIST_END_POINT", System.getenv("FETCH_OWNED_CONFIGS_LIST_END_POINT"));
        // service report
        ProcessingResult<String> serviceReportsRootEndPoint =
        Parse.toString("SERVICE_REPORTS_ROOT_END_POINT", System.getenv("SERVICE_REPORTS_ROOT_END_POINT"));

        ProcessingResult<String> serviceReportsFetchOwnedByIdEndPoint =
        Parse.toString("SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT", System.getenv("SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT"));

        ProcessingResult<String> serviceReportsReplaceOwnedContentByIdEndPoint =
        Parse.toString("SERVICE_REPORTS_REPLACE_OWNED_CONTENT_BY_ID_END_POINT", System.getenv("SERVICE_REPORTS_REPLACE_OWNED_CONTENT_BY_ID_END_POINT"));

        // tokens
        ProcessingResult<String> tokensRootEndPointResult = 
        Parse.toString("TOKENS_ROOT_END_POINT", System.getenv("TOKENS_ROOT_END_POINT"));
        
        ProcessingResult<String> approveAccessToEndPointResult = 
        Parse.toString("APPROVE_ACCESS_TO_END_POINT_END_POINT", System.getenv("APPROVE_ACCESS_TO_END_POINT_END_POINT"));
        
        // universal
        ProcessingResult<String> universalRootEndPointResult = 
        Parse.toString("UNIVERSAL_ROOT_END_POINT", System.getenv("UNIVERSAL_ROOT_END_POINT"));
        
        ProcessingResult<String> universalExisDataByIdResult = 
        Parse.toString("UNIVERSAL_EXIST_DATA_BY_ID_END_POINT", System.getenv("UNIVERSAL_EXIST_DATA_BY_ID_END_POINT"));
        ProcessingResult<String> universalFetchDataByIdResult = 
        Parse.toString("UNIVERSAL_FETCH_DATA_BY_ID_END_POINT", System.getenv("UNIVERSAL_FETCH_DATA_BY_ID_END_POINT"));
        ProcessingResult<String> universalFetchAllDataEndPointResult = 
        Parse.toString("UNIVERSAL_FETCH_ALL_DATA_END_POINT", System.getenv("UNIVERSAL_FETCH_ALL_DATA_END_POINT"));
        
        ProcessingResult<String> universalPlaceDataEndPointResult = 
        Parse.toString("UNIVERSAL_PLACE_DATA_END_POINT", System.getenv("UNIVERSAL_PLACE_DATA_END_POINT"));
        ProcessingResult<String> universalReplaceDataByIdEndPointResult = 
        Parse.toString("UNIVERSAL_REPLACE_DATA_BY_ID_END_POINT", System.getenv("UNIVERSAL_REPLACE_DATA_BY_ID_END_POINT"));
        
        ProcessingResult<String> universalRemoveDataByIdEndPointResult = 
        Parse.toString("UNIVERSAL_REMOVE_DATA_BY_ID_END_POINT", System.getenv("UNIVERSAL_REMOVE_DATA_BY_ID_END_POINT"));
        
        if (infrastructureRootEndPointResult.getSuccess() && configsRootEndPointResult.getSuccess() && fetchOwnedConfigByIdResult.getSuccess() &&
            fetchOwnedConfigsListResult.getSuccess() && serviceReportsRootEndPoint.getSuccess() && serviceReportsFetchOwnedByIdEndPoint.getSuccess() &&
            serviceReportsReplaceOwnedContentByIdEndPoint.getSuccess() && tokensRootEndPointResult.getSuccess() && approveAccessToEndPointResult.getSuccess() &&
            universalRootEndPointResult.getSuccess() && universalExisDataByIdResult.getSuccess() && universalFetchDataByIdResult.getSuccess() &&
            universalFetchAllDataEndPointResult.getSuccess() && universalPlaceDataEndPointResult.getSuccess() && universalReplaceDataByIdEndPointResult.getSuccess() &&
            universalRemoveDataByIdEndPointResult.getSuccess()
        ) {
            return new EndPointConfigurations(infrastructureRootEndPointResult.getData(), configsRootEndPointResult.getData(), fetchOwnedConfigByIdResult.getData(),
            fetchOwnedConfigsListResult.getData(), serviceReportsRootEndPoint.getData(), serviceReportsFetchOwnedByIdEndPoint.getData(), 
            serviceReportsReplaceOwnedContentByIdEndPoint.getData(), tokensRootEndPointResult.getData(), approveAccessToEndPointResult.getData(),
            universalRootEndPointResult.getData(), universalExisDataByIdResult.getData(), universalFetchDataByIdResult.getData(), 
            universalFetchAllDataEndPointResult.getData(), universalPlaceDataEndPointResult.getData(), universalReplaceDataByIdEndPointResult.getData(),
            universalRemoveDataByIdEndPointResult.getData());
        }
        return null;
    }

    public ProcessingResult<EndPointConfigurations> processing() {
        try {
            EndPointConfigurations ENDPOINT_CONFIGURATIONS = tryToBuild();

            if (ENDPOINT_CONFIGURATIONS == null)
                return ProcessingResult.error(LogStatus.ERROR, "Faild build ENDPOINT_CONFIGURATIONS module.");

            return ProcessingResult.success(LogStatus.INFO, "ENDPOINT_CONFIGURATIONS module was build successfully.", ENDPOINT_CONFIGURATIONS);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building ENDPOINT_CONFIGURATIONS module", e);
        }
    }
}
