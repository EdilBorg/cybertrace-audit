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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class CyberTraceAnalyzeSitePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BACKGROUND_COLOR = new Color(0xF8FAFC);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(0x5EEAD4);
    private static final Color ACCENT_DARK = new Color(0x0F766E);
    private static final Color ACCENT_HOVER = new Color(0x14B8A6);
    private static final Color TEXT_DARK = new Color(0x1F2937);
    private static final Color TEXT_MUTED = new Color(0x6B7280);
    private static final Color BORDER_COLOR = new Color(0xD1D5DB);
    private static final Color BORDER_FOCUS = new Color(0x5EEAD4);

    public CyberTraceAnalyzeSitePanel() {
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BACKGROUND_COLOR);

        JPanel card = createCard();
        centerWrapper.add(card);

        add(centerWrapper, BorderLayout.CENTER);
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(40, 48, 40, 48)));
        card.setPreferredSize(new Dimension(520, 0));
        card.setMaximumSize(new Dimension(520, Integer.MAX_VALUE));

        JLabel iconLabel = new JLabel("🔍");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(CENTER_ALIGNMENT);
        iconLabel.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Nova análise de segurança");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel description = new JLabel("<html><center>Introduz o endereço do site que pretendes testar.<br>A análise incluirá spider, scan passivo e scan ativo.</center></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(TEXT_MUTED);
        description.setAlignmentX(CENTER_ALIGNMENT);
        description.setBorder(new EmptyBorder(0, 0, 24, 0));

        JLabel urlLabel = new JLabel("URL do site");
        urlLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        urlLabel.setForeground(TEXT_DARK);
        urlLabel.setAlignmentX(CENTER_ALIGNMENT);
        urlLabel.setBorder(new EmptyBorder(0, 0, 8, 0));

        JTextField urlField = new JTextField("https://");
        urlField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        urlField.setForeground(TEXT_DARK);
        urlField.setBackground(Color.WHITE);
        urlField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(12, 16, 12, 16)));
        urlField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        urlField.setAlignmentX(CENTER_ALIGNMENT);
        urlField.setCaretColor(ACCENT_COLOR);

        urlField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                urlField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_FOCUS, 2),
                        new EmptyBorder(10, 14, 10, 14)));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                urlField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR),
                        new EmptyBorder(12, 16, 12, 16)));
            }
        });

        JButton analyzeButton = new JButton("Iniciar análise");
        analyzeButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        analyzeButton.setForeground(Color.WHITE);
        analyzeButton.setBackground(ACCENT_COLOR);
        analyzeButton.setFocusPainted(false);
        analyzeButton.setBorder(new EmptyBorder(14, 32, 14, 32));
        analyzeButton.setAlignmentX(CENTER_ALIGNMENT);
        analyzeButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        analyzeButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_DARK),
                new EmptyBorder(14, 32, 14, 32)));

        analyzeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                analyzeButton.setBackground(ACCENT_HOVER);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                analyzeButton.setBackground(ACCENT_COLOR);
            }
        });

        analyzeButton.addActionListener(e -> {
            String url = urlField.getText().trim();
            if (!url.isEmpty() && !url.equals("https://")) {
                analyzeButton.setText("A iniciar...");
                analyzeButton.setEnabled(false);
                // TODO: Implement actual scan initiation
                javax.swing.SwingUtilities.invokeLater(() -> {
                    analyzeButton.setText("Iniciar análise");
                    analyzeButton.setEnabled(true);
                });
            }
        });

        JLabel infoLabel = new JLabel("<html><center>A análise pode demorar vários minutos dependendo do tamanho do site.<br>Os resultados aparecerão nas páginas Sites e Vulnerabilidades.</center></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(TEXT_MUTED);
        infoLabel.setAlignmentX(CENTER_ALIGNMENT);
        infoLabel.setBorder(new EmptyBorder(24, 0, 0, 0));

        card.add(iconLabel);
        card.add(title);
        card.add(description);
        card.add(urlLabel);
        card.add(urlField);
        card.add(Box.createVerticalStrut(16));
        card.add(analyzeButton);
        card.add(infoLabel);

        return card;
    }
}