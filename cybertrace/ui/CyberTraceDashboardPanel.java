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
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import org.zaproxy.cybertrace.data.ZapDataProvider;
import org.zaproxy.cybertrace.model.SessionInfo;
import org.zaproxy.zap.utils.DisplayUtils;

public class CyberTraceDashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BACKGROUND_COLOR = new Color(0xF8FAFC);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(0x5EEAD4);
    private static final Color ACCENT_DARK = new Color(0x0F766E);
    private static final Color TEXT_DARK = new Color(0x1F2937);
    private static final Color TEXT_MUTED = new Color(0x6B7280);
    private static final Color HIGH_RISK_COLOR = new Color(0xEF4444);
    private static final Color MEDIUM_RISK_COLOR = new Color(0xF59E0B);
    private static final Color LOW_RISK_COLOR = new Color(0x3B82F6);
    private static final Color INFO_RISK_COLOR = new Color(0x6B7280);

    private final ZapDataProvider dataProvider;
    private JPanel sitesAnalisadosLabel;
    private JPanel vulnerabilidadesLabel;
    private JPanel riscoAltoLabel;
    private JPanel analisesConcluidasLabel;

    public CyberTraceDashboardPanel(ZapDataProvider dataProvider) {
        this.dataProvider = dataProvider;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JScrollPane scrollPane = new JScrollPane(createContent());
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BACKGROUND_COLOR);
        content.setBorder(new EmptyBorder(8, 8, 24, 8));

        content.add(createHeader());
        content.add(Box.createVerticalStrut(24));
        content.add(createMetricsGrid());
        content.add(Box.createVerticalStrut(24));
        content.add(createRecentActivitySection());

        return content;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND_COLOR);
        header.setBorder(new EmptyBorder(0, 8, 0, 8));

        JLabel title = new JLabel("Painel principal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Visão geral da segurança dos seus sites");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setBorder(new EmptyBorder(8, 0, 0, 0));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);
        return header;
    }

    private JPanel createMetricsGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 0));
        grid.setBackground(BACKGROUND_COLOR);
        grid.setBorder(new EmptyBorder(0, 8, 0, 8));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        sitesAnalisadosLabel = createMetricCard("Sites analisados", "0", ACCENT_COLOR, ACCENT_DARK);
        vulnerabilidadesLabel = createMetricCard("Vulnerabilidades", "0", MEDIUM_RISK_COLOR, new Color(0xB45309));
        riscoAltoLabel = createMetricCard("Risco alto", "0", HIGH_RISK_COLOR, new Color(0x991B1B));
        analisesConcluidasLabel = createMetricCard("Análises concluídas", "0", LOW_RISK_COLOR, new Color(0x1D4ED8));

        grid.add(sitesAnalisadosLabel);
        grid.add(vulnerabilidadesLabel);
        grid.add(riscoAltoLabel);
        grid.add(analisesConcluidasLabel);

        return grid;
    }

    private JPanel createMetricCard(String title, String value, Color accentColor, Color accentDark) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(TEXT_DARK);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createRecentActivitySection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(BACKGROUND_COLOR);
        section.setBorder(new EmptyBorder(0, 8, 0, 8));

        JLabel sectionTitle = new JLabel("Atividade recente");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_DARK);
        sectionTitle.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel activityCards = new JPanel();
        activityCards.setLayout(new BoxLayout(activityCards, BoxLayout.Y_AXIS));
        activityCards.setBackground(BACKGROUND_COLOR);

        SessionInfo sessionInfo = dataProvider.getSessionInfo();
        if (sessionInfo.hasSession()) {
            activityCards.add(createActivityCard(
                    "Sessão ativa",
                    sessionInfo.getSessionName() + (sessionInfo.getFileName() != null ? " • " + sessionInfo.getFileName() : ""),
                    "Nova sessão iniciada",
                    ACCENT_COLOR));
            activityCards.add(Box.createVerticalStrut(12));
            activityCards.add(createActivityCard(
                    "Sites descobertos",
                    sessionInfo.getHostCount() + " host(s) encontrado(s)",
                    "Última varredura",
                    LOW_RISK_COLOR));
            activityCards.add(Box.createVerticalStrut(12));
            activityCards.add(createActivityCard(
                    "Alertas detectados",
                    sessionInfo.getAlertCount() + " vulnerabilidade(s) no total",
                    "Ver página Vulnerabilidades",
                    HIGH_RISK_COLOR));
        } else {
            JLabel emptyLabel = new JLabel("<html><center>Nenhuma sessão ativa.<br>Use \"Analisar site\" para iniciar uma nova análise.</center></html>");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            emptyLabel.setForeground(TEXT_MUTED);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setBorder(new EmptyBorder(40, 40, 40, 40));
            activityCards.add(emptyLabel);
        }

        JScrollPane scrollPane = new JScrollPane(activityCards);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(0, 200));

        section.add(sectionTitle, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);

        return section;
    }

    private JPanel createActivityCard(String title, String description, String action, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE5E7EB)),
                new EmptyBorder(16, 20, 16, 20)));

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(CARD_WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_DARK);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(TEXT_MUTED);
        descLabel.setBorder(new EmptyBorder(4, 0, 0, 0));

        left.add(titleLabel, BorderLayout.NORTH);
        left.add(descLabel, BorderLayout.CENTER);

        JLabel actionLabel = new JLabel(action);
        actionLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        actionLabel.setForeground(accentColor);
        actionLabel.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        actionLabel.setBorder(new EmptyBorder(0, 16, 0, 0));

        card.add(left, BorderLayout.CENTER);
        card.add(actionLabel, BorderLayout.EAST);

        return card;
    }

    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            SessionInfo sessionInfo = dataProvider.getSessionInfo();

            if (sessionInfo.hasSession()) {
                sitesAnalisadosLabel.removeAll();
                sitesAnalisadosLabel.setLayout(new BorderLayout());
                sitesAnalisadosLabel.add(createMetricTitle("Sites analisados"), BorderLayout.NORTH);
                sitesAnalisadosLabel.add(createMetricValue(String.valueOf(sessionInfo.getHostCount())), BorderLayout.CENTER);

                vulnerabilidadesLabel.removeAll();
                vulnerabilidadesLabel.setLayout(new BorderLayout());
                vulnerabilidadesLabel.add(createMetricTitle("Vulnerabilidades"), BorderLayout.NORTH);
                vulnerabilidadesLabel.add(createMetricValue(String.valueOf(dataProvider.getTotalAlerts())), BorderLayout.CENTER);

                riscoAltoLabel.removeAll();
                riscoAltoLabel.setLayout(new BorderLayout());
                riscoAltoLabel.add(createMetricTitle("Risco alto"), BorderLayout.NORTH);
                riscoAltoLabel.add(createMetricValue(String.valueOf(dataProvider.getHighRiskAlertCount())), BorderLayout.CENTER);

                analisesConcluidasLabel.removeAll();
                analisesConcluidasLabel.setLayout(new BorderLayout());
                analisesConcluidasLabel.add(createMetricTitle("Análises concluídas"), BorderLayout.NORTH);
                analisesConcluidasLabel.add(createMetricValue(String.valueOf(dataProvider.getCompletedScanCount())), BorderLayout.CENTER);
            } else {
                sitesAnalisadosLabel.removeAll();
                sitesAnalisadosLabel.setLayout(new BorderLayout());
                sitesAnalisadosLabel.add(createMetricTitle("Sites analisados"), BorderLayout.NORTH);
                sitesAnalisadosLabel.add(createMetricValue("0"), BorderLayout.CENTER);

                vulnerabilidadesLabel.removeAll();
                vulnerabilidadesLabel.setLayout(new BorderLayout());
                vulnerabilidadesLabel.add(createMetricTitle("Vulnerabilidades"), BorderLayout.NORTH);
                vulnerabilidadesLabel.add(createMetricValue("0"), BorderLayout.CENTER);

                riscoAltoLabel.removeAll();
                riscoAltoLabel.setLayout(new BorderLayout());
                riscoAltoLabel.add(createMetricTitle("Risco alto"), BorderLayout.NORTH);
                riscoAltoLabel.add(createMetricValue("0"), BorderLayout.CENTER);

                analisesConcluidasLabel.removeAll();
                analisesConcluidasLabel.setLayout(new BorderLayout());
                analisesConcluidasLabel.add(createMetricTitle("Análises concluídas"), BorderLayout.NORTH);
                analisesConcluidasLabel.add(createMetricValue("0"), BorderLayout.CENTER);
            }

            revalidate();
            repaint();
        });
    }

    private JLabel createMetricTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private JLabel createMetricValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 32));
        label.setForeground(TEXT_DARK);
        return label;
    }
}