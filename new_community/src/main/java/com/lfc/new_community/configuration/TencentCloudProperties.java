package com.lfc.new_community.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "tencent.cloud")
public class TencentCloudProperties {

    private String secretId = "";

    private String secretKey = "";

    private String region = "ap-beijing";

    private String endpoint = "iai.tencentcloudapi.com";

    private String iaiGroupId = "smart_community_residents";

    private Double searchScoreThreshold = 75.0;
}
