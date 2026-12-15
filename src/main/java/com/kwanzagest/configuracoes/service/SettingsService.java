package com.kwanzagest.configuracoes.service;

import com.kwanzagest.configuracoes.dto.request.UpdateSettingsRequest;
import com.kwanzagest.configuracoes.dto.response.SettingsResponse;

public interface SettingsService {

    SettingsResponse getCurrentSettings();

    SettingsResponse updateSettings(UpdateSettingsRequest request);
}