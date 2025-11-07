package com.yourcompany.openplatform.dto;

import com.yourcompany.openplatform.entity.Application;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateApplicationRequest {

    @NotNull(message = "Developer ID is required")
    private Long developerId;

    @NotBlank(message = "App name is required")
    private String appName;

    private String appDescription;

    @NotNull(message = "App type is required")
    private Application.AppType appType;
}
