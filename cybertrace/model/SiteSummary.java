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
import java.util.List;

public class SiteSummary {

    private final String host;
    private final boolean inScope;
    private final int urlCount;
    private final Instant lastAccess;
    private final List<String> urls;

    public SiteSummary(String host, boolean inScope, int urlCount, Instant lastAccess, List<String> urls) {
        this.host = host;
        this.inScope = inScope;
        this.urlCount = urlCount;
        this.lastAccess = lastAccess;
        this.urls = urls;
    }

    public String getHost() {
        return host;
    }

    public boolean isInScope() {
        return inScope;
    }

    public int getUrlCount() {
        return urlCount;
    }

    public Instant getLastAccess() {
        return lastAccess;
    }

    public List<String> getUrls() {
        return urls;
    }

    public String getScopeDisplay() {
        return inScope ? "Em scope" : "Fora de scope";
    }
}