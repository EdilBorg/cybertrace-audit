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
package org.zaproxy.cybertrace.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractPanel;
import org.zaproxy.cybertrace.data.ZapDataProvider;
import org.zaproxy.zap.utils.DisplayUtils;

public class CyberTracePanel extends AbstractPanel {

    private static final long serialVersionUID = 1L;

    private static final Color SIDEBAR_COLOR = new Color(0x111827);
    private static final Color BACKGROUND_COLOR = new Color(0xF8FAFC);
    private static final Color ACCENT_COLOR = new Color(0x5EEAD4);
    private static final Color ACCENT_DARK = new Color(0x0F766E);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(0x1F2937);
    private static final Color TEXT_MUTED = new Color(0x6B7280);

    private final ZapDataProvider dataProvider;
    private final List<NavItem> navItems = new ArrayList<>();
    private JPanel sidebar;
    private JPanel contentArea;
    private JPanel currentContentPanel;
    private CyberTraceDashboardPanel dashboardPanel;
    private CyberTraceSitesPanel sitesPanel;
    private CyberTraceVulnerabilitiesPanel vulnerabilitiesPanel;

    public CyberTracePanel(ZapDataProvider dataProvider) {
        super();
        this.dataProvider = dataProvider;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);

        createSidebar();
        createContentArea();

        add(sidebar, BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);

        showDashboard();
    }

    private void createSidebar() {
        sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setMinimumSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel logoLabel = new JLabel("CyberTrace");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(CENTER_ALIGNMENT);
        logoLabel.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel subtitleLabel = new JLabel("Proteção ativa");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(0x9CA3AF));
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);
        subtitleLabel.setBorder(new EmptyBorder(0, 0, 30, 0));

        sidebar.add(logoLabel);
        sidebar.add(subtitleLabel);

        String[] navLabels = {
            "Painel principal",
            "Analisar site",
            "Sites",
            "Vulnerabilidades",
            "Histórico",
            "Relatórios",
            "Configurações"
        };

        for (int i = 0; i < navLabels.length; i++) {
            final int index = i;
            JPanel navItem = createNavItem(navLabels[i], index == 0);
            navItem.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectNavItem(index);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (navItems.get(index).isSelected()) {
                        return;
                    }
                    navItem.setBackground(new Color(0x1F2937));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (navItems.get(index).isSelected()) {
                        return;
                    }
                    navItem.setBackground(SIDEBAR_COLOR);
                }
            });
            sidebar.add(navItem);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());
    }

    private JPanel createNavItem(String label, boolean selected) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(selected ? new Color(0x1F2937) : SIDEBAR_COLOR);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 14));
        labelComponent.setForeground(selected ? ACCENT_COLOR : Color.WHITE);

        if (selected) {
            JPanel indicator = new JPanel();
            indicator.setBackground(ACCENT_COLOR);
            indicator.setPreferredSize(new Dimension(3, 0));
            panel.add(indicator, BorderLayout.WEST);
        }

        panel.add(labelComponent, BorderLayout.CENTER);
        navItems.add(new NavItem(panel, labelComponent, selected));
        return panel;
    }

    private void createContentArea() {
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BACKGROUND_COLOR);
        contentArea.setBorder(new EmptyBorder(24, 24, 24, 24));
    }

    private void selectNavItem(int index) {
        for (int i = 0; i < navItems.size(); i++) {
            NavItem item = navItems.get(i);
            boolean isSelected = i == index;
            item.setSelected(isSelected);
            JPanel panel = item.panel;
            if (isSelected) {
                panel.setBackground(new Color(0x1F2937));
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT_COLOR),
                        new EmptyBorder(12, 17, 12, 20)));
                item.label.setForeground(ACCENT_COLOR);
                item.label.setFont(item.label.getFont().deriveFont(Font.BOLD));
            } else {
                panel.setBackground(SIDEBAR_COLOR);
                panel.setBorder(new EmptyBorder(12, 20, 12, 20));
                item.label.setForeground(Color.WHITE);
                item.label.setFont(item.label.getFont().deriveFont(Font.PLAIN));
            }
        }

        switch (index) {
            case 0 -> showDashboard();
            case 1 -> showAnalyzeSite();
            case 2 -> showSites();
            case 3 -> showVulnerabilities();
            case 4 -> showHistory();
            case 5 -> showReports();
            case 6 -> showSettings();
        }
    }

    private void showPanel(JPanel panel) {
        if (currentContentPanel != null) {
            contentArea.remove(currentContentPanel);
        }
        currentContentPanel = panel;
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void showDashboard() {
        if (dashboardPanel == null) {
            dashboardPanel = new CyberTraceDashboardPanel(dataProvider);
        }
        dashboardPanel.refresh();
        showPanel(dashboardPanel);
    }

    private void showAnalyzeSite() {
        JPanel panel = new CyberTraceAnalyzeSitePanel();
        showPanel(panel);
    }

    private void showSites() {
        if (sitesPanel == null) {
            sitesPanel = new CyberTraceSitesPanel(dataProvider);
        }
        sitesPanel.refresh();
        showPanel(sitesPanel);
    }

    private void showVulnerabilities() {
        if (vulnerabilitiesPanel == null) {
            vulnerabilitiesPanel = new CyberTraceVulnerabilitiesPanel(dataProvider);
        }
        vulnerabilitiesPanel.refresh();
        showPanel(vulnerabilitiesPanel);
    }

    private void showHistory() {
        JPanel panel = createPlaceholderPanel("Histórico", "Histórico de análises será implementado em breve.");
        showPanel(panel);
    }

    private void showReports() {
        JPanel panel = createPlaceholderPanel("Relatórios", "Geração de relatórios será implementada em breve.");
        showPanel(panel);
    }

    private void showSettings() {
        JPanel panel = createPlaceholderPanel("Configurações", "Configurações do CyberTrace serão implementadas em breve.");
        showPanel(panel);
    }

    private JPanel createPlaceholderPanel(String title, String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        messageLabel.setForeground(TEXT_MUTED);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(messageLabel, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public String getName() {
        return "CyberTrace";
    }

    public String getDescription() {
        return "CyberTrace - Interface de segurança informática";
    }

    private static class NavItem {
        final JPanel panel;
        final JLabel label;
        boolean selected;

        NavItem(JPanel panel, JLabel label, boolean selected) {
            this.panel = panel;
            this.label = label;
            this.selected = selected;
        }

        boolean isSelected() {
            return selected;
        }

        void setSelected(boolean selected) {
            this.selected = selected;
        }
    }
}