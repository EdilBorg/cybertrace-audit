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

public class SessionInfo {

    private final String sessionName;
    private final String fileName;
    private final boolean isNewState;
    private final Instant creationTime;
    private final int hostCount;
    private final int alertCount;

    public SessionInfo(
            String sessionName,
            String fileName,
            boolean isNewState,
            Instant creationTime,
            int hostCount,
            int alertCount) {
        this.sessionName = sessionName;
        this.fileName = fileName;
        this.isNewState = isNewState;
        this.creationTime = creationTime;
        this.hostCount = hostCount;
        this.alertCount = alertCount;
    }

    public String getSessionName() {
        return sessionName;
    }

    public String getFileName() {
        return fileName;
    }

    public boolean isNewState() {
        return isNewState;
    }

    public Instant getCreationTime() {
        return creationTime;
    }

    public int getHostCount() {
        return hostCount;
    }

    public int getAlertCount() {
        return alertCount;
    }

    public boolean hasSession() {
        return sessionName != null && !sessionName.isEmpty();
    }
}