package com.application.DeploymentApplication;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DatabaseConfig {
    private String url;
    private String username;
    private String password;
    private String driverClassName;
    private String hibernateDdlAuto;
}
