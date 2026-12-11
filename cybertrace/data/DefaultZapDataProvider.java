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
package org.zaproxy.cybertrace.data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;
import javax.swing.tree.TreeNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordAlert;
import org.parosproxy.paros.db.TableAlert;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteMap;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.cybertrace.model.AlertSummary;
import org.zaproxy.cybertrace.model.ScanSummary;
import org.zaproxy.cybertrace.model.SessionInfo;
import org.zaproxy.cybertrace.model.SiteSummary;
import org.parosproxy.paros.control.Control;
import org.zaproxy.zap.extension.alert.ExtensionAlert;
import org.zaproxy.zap.extension.ascan.ActiveScan;
import org.zaproxy.zap.extension.ascan.ExtensionActiveScan;
import org.zaproxy.zap.model.Context;

public class DefaultZapDataProvider implements ZapDataProvider {

    private static final Logger LOGGER = LogManager.getLogger(DefaultZapDataProvider.class);

    @Override
    public SessionInfo getSessionInfo() {
        try {
            Model model = Model.getSingleton();
            Session session = model.getSession();

            if (session == null) {
                return new SessionInfo(null, null, true, Instant.now(), 0, 0);
            }

            SiteMap siteMap = session.getSiteTree();
            int hostCount = countHosts(siteMap);
            int alertCount = getTotalAlerts();

            return new SessionInfo(
                    session.getSessionName(),
                    session.getFileName(),
                    session.isNewState(),
                    Instant.ofEpochMilli(System.currentTimeMillis()),
                    hostCount,
                    alertCount);
        } catch (Exception e) {
            LOGGER.error("Failed to get session info", e);
            return new SessionInfo(null, null, true, Instant.now(), 0, 0);
        }
    }

    @Override
    public List<SiteSummary> getSites() {
        List<SiteSummary> sites = new ArrayList<>();
        try {
            Model model = Model.getSingleton();
            Session session = model.getSession();
            if (session == null) {
                return Collections.emptyList();
            }

            SiteMap siteMap = session.getSiteTree();
            SiteNode root = siteMap.getRoot();
            if (root == null) {
                return Collections.emptyList();
            }

            Enumeration<?> children = root.children();
            while (children.hasMoreElements()) {
                SiteNode node = (SiteNode) children.nextElement();
                String host = extractHost(node);
                if (host != null && !host.isEmpty()) {
                    int urlCount = countUrls(node);
                    boolean inScope = isNodeInScope(node);
                    Instant lastAccess = getLastAccess(node);
                    List<String> urls = extractUrls(node);
                    sites.add(new SiteSummary(host, inScope, urlCount, lastAccess, urls));
                }
            }

            sites.sort(Comparator.comparing(SiteSummary::getHost));
            return sites;
        } catch (Exception e) {
            LOGGER.error("Failed to get sites", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<SiteSummary> getSitesInScope() {
        return getSites().stream().filter(SiteSummary::isInScope).toList();
    }

    @Override
    public List<SiteSummary> getSitesOutOfScope() {
        return getSites().stream().filter(s -> !s.isInScope()).toList();
    }

    @Override
    public List<AlertSummary> getAlerts() {
        List<AlertSummary> alerts = new ArrayList<>();
        try {
            ExtensionAlert extAlert = getExtensionAlert();
            if (extAlert == null) {
                return Collections.emptyList();
            }

            List<Alert> allAlerts = extAlert.getAllAlerts();
            for (Alert alert : allAlerts) {
                if (alert != null && alert.getConfidence() != Alert.CONFIDENCE_FALSE_POSITIVE) {
                    alerts.add(AlertSummary.fromAlert(alert));
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to get alerts", e);
        }
        return alerts;
    }

    @Override
    public List<AlertSummary> getAlertsByRisk(int risk) {
        return getAlerts().stream()
                .filter(a -> a.getRisk() == risk)
                .toList();
    }

    @Override
    public List<AlertSummary> getHighRiskAlerts() {
        return getAlertsByRisk(Alert.RISK_HIGH);
    }

    @Override
    public int getTotalAlerts() {
        try {
            ExtensionAlert extAlert = getExtensionAlert();
            if (extAlert == null) {
                return 0;
            }
            return extAlert.getAllAlerts().size();
        } catch (Exception e) {
            LOGGER.error("Failed to get total alerts", e);
            return 0;
        }
    }

    @Override
    public int getHighRiskAlertCount() {
        try {
            Model model = Model.getSingleton();
            TableAlert tableAlert = model.getDb().getTableAlert();
            Vector<Integer> alertIds = tableAlert.getAlertList();
            int count = 0;
            for (int alertId : alertIds) {
                RecordAlert recAlert = tableAlert.read(alertId);
                if (recAlert != null && recAlert.getRisk() == Alert.RISK_HIGH
                        && recAlert.getConfidence() != Alert.CONFIDENCE_FALSE_POSITIVE) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            LOGGER.error("Failed to get high risk alert count", e);
            return 0;
        }
    }

    @Override
    public List<ScanSummary> getSpiderScans() {
        List<ScanSummary> scans = new ArrayList<>();
        try {
            // Use reflection to avoid compile-time dependency on spider extension
            Class<?> extSpiderClass = Class.forName("org.zaproxy.zap.extension.spider.ExtensionSpider");
            @SuppressWarnings("unchecked")
            Class<? extends org.parosproxy.paros.extension.Extension> extSpiderClassTyped = (Class<? extends org.parosproxy.paros.extension.Extension>) extSpiderClass;
            Object extSpider = Control.getSingleton().getExtensionLoader().getExtension(extSpiderClassTyped);
            if (extSpider != null) {
                java.lang.reflect.Method getSpiders = extSpiderClass.getMethod("getSpiders");
                @SuppressWarnings("unchecked")
                List<Object> spiders = (List<Object>) getSpiders.invoke(extSpider);
                for (Object spider : spiders) {
                    if (spider != null) {
                        scans.add(convertSpiderToSummary(spider));
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            // Spider extension not available
            LOGGER.debug("Spider extension not available");
        } catch (Exception e) {
            LOGGER.error("Failed to get spider scans", e);
        }
        return scans;
    }

    @Override
    public List<ScanSummary> getActiveScans() {
        List<ScanSummary> scans = new ArrayList<>();
        try {
            ExtensionActiveScan extAscan = getExtensionActiveScan();
            if (extAscan != null) {
                List<ActiveScan> activeScans = extAscan.getActiveScans();
                for (ActiveScan scan : activeScans) {
                    if (scan != null) {
                        scans.add(convertActiveScanToSummary(scan));
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to get active scans", e);
        }
        return scans;
    }

    @Override
    public List<ScanSummary> getCompletedScans() {
        List<ScanSummary> allScans = new ArrayList<>();
        allScans.addAll(getSpiderScans());
        allScans.addAll(getActiveScans());
        return allScans.stream().filter(ScanSummary::isCompleted).toList();
    }

    @Override
    public int getCompletedScanCount() {
        return getCompletedScans().size();
    }

    @Override
    public void refresh() {
        // No-op for now, data is fetched on demand
    }

    private ExtensionAlert getExtensionAlert() {
        try {
            return Control.getSingleton().getExtensionLoader().getExtension(ExtensionAlert.class);
        } catch (Exception e) {
            return null;
        }
    }

    private ExtensionActiveScan getExtensionActiveScan() {
        try {
            return Control.getSingleton().getExtensionLoader().getExtension(ExtensionActiveScan.class);
        } catch (Exception e) {
            return null;
        }
    }

    private int countHosts(SiteMap siteMap) {
        SiteNode root = siteMap.getRoot();
        if (root == null) {
            return 0;
        }
        int count = 0;
        Enumeration<?> children = root.children();
        while (children.hasMoreElements()) {
            SiteNode node = (SiteNode) children.nextElement();
            if (extractHost(node) != null) {
                count++;
            }
        }
        return count;
    }

    private String extractHost(SiteNode node) {
        try {
            HistoryReference href = node.getHistoryReference();
            if (href != null) {
                org.apache.commons.httpclient.URI uri = href.getURI();
                if (uri != null) {
                    return uri.getHost();
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    private int countUrls(SiteNode node) {
        int count = 0;
        for (int i = 0; i < node.getChildCount(); i++) {
            TreeNode child = node.getChildAt(i);
            if (child instanceof SiteNode) {
                count += countUrls((SiteNode) child);
            }
        }
        if (node.getHistoryReference() != null) {
            count++;
        }
        return count;
    }

    private boolean isNodeInScope(SiteNode node) {
        try {
            Session session = Model.getSingleton().getSession();
            if (session == null) {
                return false;
            }
            HistoryReference href = node.getHistoryReference();
            if (href != null) {
                return session.isInScope(href.getURI().toString());
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private Instant getLastAccess(SiteNode node) {
        try {
            HistoryReference href = node.getHistoryReference();
            if (href != null) {
                return Instant.ofEpochMilli(href.getHttpMessage().getTimeSentMillis());
            }
        } catch (Exception e) {
            // Ignore
        }
        return Instant.now();
    }

    private List<String> extractUrls(SiteNode node) {
        List<String> urls = new ArrayList<>();
        extractUrlsRecursive(node, urls);
        return urls;
    }

    private void extractUrlsRecursive(SiteNode node, List<String> urls) {
        try {
            HistoryReference href = node.getHistoryReference();
            if (href != null) {
                urls.add(href.getURI().toString());
            }
        } catch (Exception e) {
            // Ignore
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            TreeNode child = node.getChildAt(i);
            if (child instanceof SiteNode) {
                extractUrlsRecursive((SiteNode) child, urls);
            }
        }
    }

    private ScanSummary convertSpiderToSummary(Object spider) {
        // Spider extension might not be available in core ZAP
        // Using reflection to avoid compile-time dependency
        try {
            java.lang.reflect.Method getProgress = spider.getClass().getMethod("getProgress");
            java.lang.reflect.Method isStopped = spider.getClass().getMethod("isStopped");
            java.lang.reflect.Method isPaused = spider.getClass().getMethod("isPaused");
            java.lang.reflect.Method getStartUrl = spider.getClass().getMethod("getStartUrl");
            java.lang.reflect.Method getStartTime = spider.getClass().getMethod("getStartTime");
            java.lang.reflect.Method isComplete = spider.getClass().getMethod("isComplete");

            int progress = (int) getProgress.invoke(spider);
            boolean stopped = (boolean) isStopped.invoke(spider);
            boolean paused = (boolean) isPaused.invoke(spider);
            Object startUrlObj = getStartUrl.invoke(spider);
            long startTime = (long) getStartTime.invoke(spider);
            boolean complete = (boolean) isComplete.invoke(spider);

            ScanSummary.Status status;
            if (stopped) {
                status = ScanSummary.Status.STOPPED;
            } else if (paused) {
                status = ScanSummary.Status.PAUSED;
            } else if (progress >= 100) {
                status = ScanSummary.Status.COMPLETED;
            } else {
                status = ScanSummary.Status.RUNNING;
            }

            String url = startUrlObj != null ? startUrlObj.toString() : "unknown";

            return new ScanSummary(
                    spider.hashCode(),
                    ScanSummary.ScanType.SPIDER,
                    url,
                    status,
                    progress,
                    Instant.ofEpochMilli(startTime),
                    complete ? Instant.ofEpochMilli(System.currentTimeMillis()) : null,
                    0);
        } catch (Exception e) {
            LOGGER.debug("Failed to convert spider to summary", e);
            return new ScanSummary(
                    spider.hashCode(),
                    ScanSummary.ScanType.SPIDER,
                    "unknown",
                    ScanSummary.Status.RUNNING,
                    0,
                    Instant.now(),
                    null,
                    0);
        }
    }

    private ScanSummary convertActiveScanToSummary(ActiveScan scan) {
        ScanSummary.Status status;
        if (scan.isStop()) {
            status = ScanSummary.Status.STOPPED;
        } else if (scan.isPaused()) {
            status = ScanSummary.Status.PAUSED;
        } else if (scan.getProgress() >= 100) {
            status = ScanSummary.Status.COMPLETED;
        } else {
            status = ScanSummary.Status.RUNNING;
        }

        String targetUrl = "unknown";
        try {
            // Use reflection to access the private target field in Scanner
            java.lang.reflect.Field targetField = org.parosproxy.paros.core.scanner.Scanner.class.getDeclaredField("target");
            targetField.setAccessible(true);
            org.zaproxy.zap.model.Target target = (org.zaproxy.zap.model.Target) targetField.get(scan);
            if (target != null && target.getStartNodes() != null && !target.getStartNodes().isEmpty()) {
                org.zaproxy.zap.model.StructuralNode startNode = target.getStartNodes().get(0);
                if (startNode instanceof org.parosproxy.paros.model.SiteNode) {
                    org.parosproxy.paros.model.SiteNode siteNode = (org.parosproxy.paros.model.SiteNode) startNode;
                    org.parosproxy.paros.network.HttpMessage msg = siteNode.getHistoryReference().getHttpMessage();
                    if (msg != null) {
                        targetUrl = msg.getRequestHeader().getURI().toString();
                    }
                }
            }
        } catch (Exception e) {
            // Ignore, use default
        }

        // Get start time from scanner
        long startTime = 0;
        try {
            java.lang.reflect.Field startTimeField = org.parosproxy.paros.core.scanner.Scanner.class.getDeclaredField("startTimeMillis");
            startTimeField.setAccessible(true);
            startTime = (long) startTimeField.get(scan);
        } catch (Exception e) {
            startTime = System.currentTimeMillis();
        }

        Date timeFinished = scan.getTimeFinished();

        return new ScanSummary(
                scan.getId(),
                ScanSummary.ScanType.ACTIVE_SCAN,
                targetUrl,
                status,
                scan.getProgress(),
                Instant.ofEpochMilli(startTime),
                timeFinished != null ? timeFinished.toInstant() : null,
                scan.getTotalNewAlerts());
    }
}