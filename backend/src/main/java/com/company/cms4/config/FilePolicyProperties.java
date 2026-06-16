package com.company.cms4.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cms.attachments")
public class FilePolicyProperties {
    private long maxSingleFileBytes = 10 * 1024 * 1024L;
    private long maxRequestBytes = 20 * 1024 * 1024L;
    private List<String> allowedMimeTypes = new ArrayList<>(List.of(
        "application/pdf",
        "image/png",
        "image/jpeg",
        "text/plain",
        "text/markdown",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    ));

    public long getMaxSingleFileBytes() {
        return maxSingleFileBytes;
    }

    public void setMaxSingleFileBytes(long maxSingleFileBytes) {
        this.maxSingleFileBytes = maxSingleFileBytes;
    }

    public long getMaxRequestBytes() {
        return maxRequestBytes;
    }

    public void setMaxRequestBytes(long maxRequestBytes) {
        this.maxRequestBytes = maxRequestBytes;
    }

    public List<String> getAllowedMimeTypes() {
        return allowedMimeTypes;
    }

    public void setAllowedMimeTypes(List<String> allowedMimeTypes) {
        this.allowedMimeTypes = allowedMimeTypes;
    }
}
