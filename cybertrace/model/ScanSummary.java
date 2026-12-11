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

import java.time.Instant;

public class ScanSummary {

    public enum ScanType {
        SPIDER,
        ACTIVE_SCAN,
        PASSIVE_SCAN
    }

    public enum Status {
        RUNNING,
        PAUSED,
        COMPLETED,
        STOPPED,
        ERROR
    }

    private final int scanId;
    private final ScanType type;
    private final String targetUrl;
    private final Status status;
    private final int progress;
    private final Instant startTime;
    private final Instant endTime;
    private final int alertsFound;

    public ScanSummary(
            int scanId,
            ScanType type,
            String targetUrl,
            Status status,
            int progress,
            Instant startTime,
            Instant endTime,
            int alertsFound) {
        this.scanId = scanId;
        this.type = type;
        this.targetUrl = targetUrl;
        this.status = status;
        this.progress = progress;
        this.startTime = startTime;
        this.endTime = endTime;
        this.alertsFound = alertsFound;
    }

    public int getScanId() {
        return scanId;
    }

    public ScanType getType() {
        return type;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public Status getStatus() {
        return status;
    }

    public int getProgress() {
        return progress;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public int getAlertsFound() {
        return alertsFound;
    }

    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    public String getTypeDisplay() {
        return switch (type) {
            case SPIDER -> "Spider";
            case ACTIVE_SCAN -> "Active Scan";
            case PASSIVE_SCAN -> "Passive Scan";
        };
    }

    public String getStatusDisplay() {
        return switch (status) {
            case RUNNING -> "Em execução";
            case PAUSED -> "Pausado";
            case COMPLETED -> "Concluído";
            case STOPPED -> "Parado";
            case ERROR -> "Erro";
        };
    }
}