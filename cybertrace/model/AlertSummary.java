/*
 * Zed Attack Proxy (ZAP) and its related class files.
 *
 * ZAP is an HTTP/HTTPS proxy for assessing web application security.
 *
 * Copyright 2024 The ZAP Development Team
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.zaproxy.cybertrace.model;

import org.parosproxy.paros.core.scanner.Alert;

public class AlertSummary {

    private final int alertId;
    private final String name;
    private final int risk;
    private final int confidence;
    private final String host;
    private final String url;
    private final String param;
    private final String description;

    public AlertSummary(
            int alertId,
            String name,
            int risk,
            int confidence,
            String host,
            String url,
            String param,
            String description) {
        this.alertId = alertId;
        this.name = name;
        this.risk = risk;
        this.confidence = confidence;
        this.host = host;
        this.url = url;
        this.param = param;
        this.description = description;
    }

    public static AlertSummary fromAlert(Alert alert) {
        return new AlertSummary(
                alert.getAlertId(),
                alert.getName(),
                alert.getRisk(),
                alert.getConfidence(),
                extractHost(alert.getUri()),
                alert.getUri(),
                alert.getParam(),
                alert.getDescription());
    }

    private static String extractHost(String uri) {
        try {
            java.net.URL url = new java.net.URL(uri);
            return url.getHost();
        } catch (Exception e) {
            return "unknown";
        }
    }

    public int getAlertId() {
        return alertId;
    }

    public String getName() {
        return name;
    }

    public int getRisk() {
        return risk;
    }

    public String getRiskDisplay() {
        return switch (risk) {
            case Alert.RISK_HIGH -> "Alto";
            case Alert.RISK_MEDIUM -> "Médio";
            case Alert.RISK_LOW -> "Baixo";
            case Alert.RISK_INFO -> "Informativo";
            default -> "Desconhecido";
        };
    }

    public int getConfidence() {
        return confidence;
    }

    public String getConfidenceDisplay() {
        return switch (confidence) {
            case Alert.CONFIDENCE_FALSE_POSITIVE -> "Falso Positivo";
            case Alert.CONFIDENCE_LOW -> "Baixa";
            case Alert.CONFIDENCE_MEDIUM -> "Média";
            case Alert.CONFIDENCE_HIGH -> "Alta";
            case Alert.CONFIDENCE_USER_CONFIRMED -> "Confirmado";
            default -> "Desconhecido";
        };
    }

    public String getHost() {
        return host;
    }

    public String getUrl() {
        return url;
    }

    public String getParam() {
        return param;
    }

    public String getDescription() {
        return description;
    }

    public boolean isFalsePositive() {
        return confidence == Alert.CONFIDENCE_FALSE_POSITIVE;
    }

    public boolean isHighRisk() {
        return risk == Alert.RISK_HIGH;
    }
}