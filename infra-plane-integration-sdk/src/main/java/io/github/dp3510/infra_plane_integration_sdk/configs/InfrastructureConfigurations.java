package io.github.dp3510.infra_plane_integration_sdk.configs;
// java
// mvn
// own

public class InfrastructureConfigurations {
    
    public final boolean IS_SERVICE;
    public final boolean IS_SERVER;
    public final boolean IS_CONNECTED_TO_INFRASTRUCTURE;

    public final String INFRASTRUCTURE_SERVER_PROTOCOL;
    public final String INFRASTRUCTURE_SERVER_HOST;
    public final int INFRASTRUCTURE_SERVER_PORT;
    public final String INFRASTRUCTURE_SERVER_ADDR;
    
    public final boolean HAS_REMOTE_CONFIG;
    public final String REMOTE_CONFIG_NAME;
    public final boolean REMOTE_CONFIG_AUTO_LOAD;

    public final boolean HAS_REMOTE_SERVICE_REPORT;
    public final String REMOTE_SERVICE_REPORT_NAME;

    public final boolean ARE_SET;

    public InfrastructureConfigurations() {
        this.IS_SERVICE = false;        
        this.IS_SERVER = false;
        this.IS_CONNECTED_TO_INFRASTRUCTURE = false;

        this.INFRASTRUCTURE_SERVER_PROTOCOL = "not-set";
        this.INFRASTRUCTURE_SERVER_HOST = "not-set";
        this.INFRASTRUCTURE_SERVER_PORT = 0;

        this.INFRASTRUCTURE_SERVER_ADDR = 
        this.INFRASTRUCTURE_SERVER_PROTOCOL + "://" +
        this.INFRASTRUCTURE_SERVER_HOST + ":" +
        this.INFRASTRUCTURE_SERVER_PORT;
        
        this.HAS_REMOTE_CONFIG = false;
        this.REMOTE_CONFIG_AUTO_LOAD = false;
        this.REMOTE_CONFIG_NAME = "not-set";

        this.HAS_REMOTE_SERVICE_REPORT = false;
        this.REMOTE_SERVICE_REPORT_NAME = "not-set";
        
        this.ARE_SET = false;
    }

    public InfrastructureConfigurations(
        boolean IS_SERVICE, 
        boolean IS_SERVER, 
        
        boolean IS_CONNECTED_TO_INFRASTRUCTURE,
        String INFRASTRUCTURE_SERVER_PROTOCOL, 
        String INFRASTRUCTURE_SERVER_HOST, 
        int INFRASTRUCTURE_SERVER_PORT,
        
        boolean HAS_REMOTE_CONFIG, 
        String REMOTE_CONFIG_NAME,
        boolean REMOTE_CONFIG_AUTO_LOAD, 

        boolean HAS_REMOTE_SERVICE_REPORT, 
        String REMOTE_SERVICE_REPORT_NAME
    ) {
        this.IS_SERVICE = IS_SERVICE;
        this.IS_SERVER = IS_SERVER;
        this.IS_CONNECTED_TO_INFRASTRUCTURE = IS_CONNECTED_TO_INFRASTRUCTURE;

        this.INFRASTRUCTURE_SERVER_PROTOCOL = INFRASTRUCTURE_SERVER_PROTOCOL;
        this.INFRASTRUCTURE_SERVER_HOST = INFRASTRUCTURE_SERVER_HOST;
        this.INFRASTRUCTURE_SERVER_PORT= INFRASTRUCTURE_SERVER_PORT;

        this.INFRASTRUCTURE_SERVER_ADDR = 
        this.INFRASTRUCTURE_SERVER_PROTOCOL + "://" +
        this.INFRASTRUCTURE_SERVER_HOST + ":" +
        this.INFRASTRUCTURE_SERVER_PORT;
        
        this.HAS_REMOTE_CONFIG = HAS_REMOTE_CONFIG;        
        this.REMOTE_CONFIG_NAME = REMOTE_CONFIG_NAME;
        this.REMOTE_CONFIG_AUTO_LOAD = REMOTE_CONFIG_AUTO_LOAD;

        this.HAS_REMOTE_SERVICE_REPORT = HAS_REMOTE_SERVICE_REPORT;
        this.REMOTE_SERVICE_REPORT_NAME = REMOTE_SERVICE_REPORT_NAME;
        
        this.ARE_SET = true;
    }
}