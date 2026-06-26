package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class MiningHarborConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String registryUrl;
    private String username;
    private String authStatus;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRegistryUrl() { return registryUrl; }
    public void setRegistryUrl(String registryUrl) { this.registryUrl = registryUrl; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getAuthStatus() { return authStatus; }
    public void setAuthStatus(String authStatus) { this.authStatus = authStatus; }
}
