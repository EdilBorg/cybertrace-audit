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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import org.zaproxy.cybertrace.data.ZapDataProvider;
import org.zaproxy.cybertrace.model.AlertSummary;
import org.zaproxy.zap.utils.DisplayUtils;
import org.parosproxy.paros.core.scanner.Alert;

public class CyberTraceVulnerabilitiesPanel extends JPanel {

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
    private VulnerabilitiesTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> riskFilter;

    public CyberTraceVulnerabilitiesPanel(ZapDataProvider dataProvider) {
        this.dataProvider = dataProvider;
        this.tableModel = new VulnerabilitiesTableModel();
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        add(createHeader(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND_COLOR);
        header.setBorder(new EmptyBorder(8, 8, 16, 8));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(BACKGROUND_COLOR);

        JLabel title = new JLabel("Vulnerabilidades");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Vulnerabilidades detectadas nas análises");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setBorder(new EmptyBorder(8, 0, 0, 0));

        left.add(title);
        left.add(subtitle);

        JPanel right = new JPanel(new BorderLayout(12, 0));
        right.setBackground(BACKGROUND_COLOR);
        right.setBorder(new EmptyBorder(0, 0, 0, 8));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 36));
        searchField.setMaximumSize(new Dimension(300, 36));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD1D5DB)),
                new EmptyBorder(0, 12, 0, 12)));
        searchField.putClientProperty("JTextField.placeholderText", "Pesquisar por nome ou URL...");

        riskFilter = new JComboBox<>(new String[]{"Todos", "Alto", "Médio", "Baixo", "Informativo"});
        riskFilter.setPreferredSize(new Dimension(140, 36));
        riskFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        riskFilter.setBackground(CARD_WHITE);

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.X_AXIS));
        filterPanel.setBackground(BACKGROUND_COLOR);
        filterPanel.add(searchField);
        filterPanel.add(Box.createHorizontalStrut(12));
        filterPanel.add(riskFilter);

        right.add(filterPanel, BorderLayout.EAST);

        searchField.addActionListener(e -> filterTable());
        riskFilter.addActionListener(e -> filterTable());

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JScrollPane createTableSection() {
        table = new JTable(tableModel);
        table.setRowHeight(52);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(CARD_WHITE);
        table.setGridColor(new Color(0xE5E7EB));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(BACKGROUND_COLOR);
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE5E7EB)));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.setSelectionBackground(new Color(0xFEF2F2));
        table.setSelectionForeground(TEXT_DARK);

        table.getColumnModel().getColumn(0).setPreferredWidth(280);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(180);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);

        table.getColumnModel().getColumn(1).setCellRenderer(new RiskCellRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new ConfidenceCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        return scrollPane;
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase().trim();
        String riskFilterValue = (String) riskFilter.getSelectedItem();
        tableModel.filter(searchText, riskFilterValue);
    }

    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            List<AlertSummary> alerts = dataProvider.getAlerts();
            tableModel.setAlerts(alerts);
            filterTable();
        });
    }

    private static class VulnerabilitiesTableModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNS = {"Vulnerabilidade", "Risco", "Confiança", "Site", "URL", "Parâmetro"};
        private List<AlertSummary> allAlerts = List.of();
        private List<AlertSummary> filteredAlerts = List.of();

        @Override
        public int getRowCount() {
            return filteredAlerts.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            AlertSummary alert = filteredAlerts.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> alert.getName();
                case 1 -> alert.getRisk();
                case 2 -> alert.getConfidence();
                case 3 -> alert.getHost();
                case 4 -> alert.getUrl();
                case 5 -> alert.getParam() != null && !alert.getParam().isEmpty() ? alert.getParam() : "—";
                default -> "";
            };
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 1 -> Integer.class;
                case 2 -> Integer.class;
                default -> String.class;
            };
        }

        void setAlerts(List<AlertSummary> alerts) {
            this.allAlerts = alerts;
            filter(currentSearch, currentRiskFilter);
        }

        private String currentSearch = "";
        private String currentRiskFilter = "Todos";

        void filter(String search, String riskFilter) {
            this.currentSearch = search.toLowerCase();
            this.currentRiskFilter = riskFilter;

            filteredAlerts = allAlerts.stream()
                    .filter(alert -> search.isEmpty()
                            || alert.getName().toLowerCase().contains(search)
                            || alert.getUrl().toLowerCase().contains(search)
                            || alert.getHost().toLowerCase().contains(search))
                    .filter(alert -> riskFilter.equals("Todos")
                            || (riskFilter.equals("Alto") && alert.getRisk() == Alert.RISK_HIGH)
                            || (riskFilter.equals("Médio") && alert.getRisk() == Alert.RISK_MEDIUM)
                            || (riskFilter.equals("Baixo") && alert.getRisk() == Alert.RISK_LOW)
                            || (riskFilter.equals("Informativo") && alert.getRisk() == Alert.RISK_INFO))
                    .toList();

            fireTableDataChanged();
        }
    }

    private static class RiskCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel label) {
                Integer risk = (Integer) value;
                String riskText;
                Color riskColor;
                if (risk == Alert.RISK_HIGH) {
                    riskText = "Alto";
                    riskColor = HIGH_RISK_COLOR;
                } else if (risk == Alert.RISK_MEDIUM) {
                    riskText = "Médio";
                    riskColor = MEDIUM_RISK_COLOR;
                } else if (risk == Alert.RISK_LOW) {
                    riskText = "Baixo";
                    riskColor = LOW_RISK_COLOR;
                } else {
                    riskText = "Informativo";
                    riskColor = INFO_RISK_COLOR;
                }
                label.setText(riskText);
                label.setForeground(riskColor);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                if (isSelected) {
                    label.setBackground(new Color(0xFEF2F2));
                } else {
                    label.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }

    private static class ConfidenceCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel label) {
                Integer confidence = (Integer) value;
                String confText;
                Color confColor;
                if (confidence == Alert.CONFIDENCE_FALSE_POSITIVE) {
                    confText = "Falso Positivo";
                    confColor = new Color(0x9CA3AF);
                } else if (confidence == Alert.CONFIDENCE_LOW) {
                    confText = "Baixa";
                    confColor = new Color(0x6B7280);
                } else if (confidence == Alert.CONFIDENCE_MEDIUM) {
                    confText = "Média";
                    confColor = new Color(0x3B82F6);
                } else if (confidence == Alert.CONFIDENCE_HIGH) {
                    confText = "Alta";
                    confColor = new Color(0x10B981);
                } else if (confidence == Alert.CONFIDENCE_USER_CONFIRMED) {
                    confText = "Confirmado";
                    confColor = new Color(0x8B5CF6);
                } else {
                    confText = "Desconhecido";
                    confColor = new Color(0x6B7280);
                }
                label.setText(confText);
                label.setForeground(confColor);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                if (isSelected) {
                    label.setBackground(new Color(0xFEF2F2));
                } else {
                    label.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }
}