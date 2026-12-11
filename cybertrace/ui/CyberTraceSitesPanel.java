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
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import org.zaproxy.cybertrace.data.ZapDataProvider;
import org.zaproxy.cybertrace.model.SiteSummary;
import org.zaproxy.zap.utils.DisplayUtils;

public class CyberTraceSitesPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BACKGROUND_COLOR = new Color(0xF8FAFC);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(0x5EEAD4);
    private static final Color ACCENT_DARK = new Color(0x0F766E);
    private static final Color TEXT_DARK = new Color(0x1F2937);
    private static final Color TEXT_MUTED = new Color(0x6B7280);
    private static final Color SCOPE_IN_COLOR = new Color(0x10B981);
    private static final Color SCOPE_OUT_COLOR = new Color(0xEF4444);

    private final ZapDataProvider dataProvider;
    private SitesTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> scopeFilter;

    public CyberTraceSitesPanel(ZapDataProvider dataProvider) {
        this.dataProvider = dataProvider;
        this.tableModel = new SitesTableModel();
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

        JLabel title = new JLabel("Sites");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Sites descobertos durante as análises");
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
        searchField.putClientProperty("JTextField.placeholderText", "Pesquisar por domínio...");

        scopeFilter = new JComboBox<>(new String[]{"Todos", "Em scope", "Fora de scope"});
        scopeFilter.setPreferredSize(new Dimension(160, 36));
        scopeFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        scopeFilter.setBackground(CARD_WHITE);

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.X_AXIS));
        filterPanel.setBackground(BACKGROUND_COLOR);
        filterPanel.add(searchField);
        filterPanel.add(Box.createHorizontalStrut(12));
        filterPanel.add(scopeFilter);

        right.add(filterPanel, BorderLayout.EAST);

        searchField.addActionListener(e -> filterTable());
        scopeFilter.addActionListener(e -> filterTable());

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JScrollPane createTableSection() {
        table = new JTable(tableModel);
        table.setRowHeight(48);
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
        table.setSelectionBackground(new Color(0xECFDF5));
        table.setSelectionForeground(TEXT_DARK);

        table.getColumnModel().getColumn(0).setPreferredWidth(250);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);

        table.getColumnModel().getColumn(1).setCellRenderer(new ScopeCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new DateCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        return scrollPane;
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase().trim();
        String scopeFilterValue = (String) scopeFilter.getSelectedItem();
        tableModel.filter(searchText, scopeFilterValue);
    }

    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            List<SiteSummary> sites = dataProvider.getSites();
            tableModel.setSites(sites);
            filterTable();
        });
    }

    private static class SitesTableModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNS = {"Site", "Estado", "URLs", "Último acesso"};
        private List<SiteSummary> allSites = List.of();
        private List<SiteSummary> filteredSites = List.of();

        @Override
        public int getRowCount() {
            return filteredSites.size();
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
            SiteSummary site = filteredSites.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> site.getHost();
                case 1 -> site.isInScope() ? "Em scope" : "Fora de scope";
                case 2 -> site.getUrlCount();
                case 3 -> site.getLastAccess() != null
                        ? java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                                .format(site.getLastAccess().atZone(java.time.ZoneId.systemDefault()))
                        : "N/A";
                default -> "";
            };
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 2 -> Integer.class;
                default -> String.class;
            };
        }

        void setSites(List<SiteSummary> sites) {
            this.allSites = sites;
            filter(currentSearch, currentScopeFilter);
        }

        private String currentSearch = "";
        private String currentScopeFilter = "Todos";

        void filter(String search, String scopeFilter) {
            this.currentSearch = search.toLowerCase();
            this.currentScopeFilter = scopeFilter;

            filteredSites = allSites.stream()
                    .filter(site -> search.isEmpty() || site.getHost().toLowerCase().contains(search))
                    .filter(site -> scopeFilter.equals("Todos")
                            || (scopeFilter.equals("Em scope") && site.isInScope())
                            || (scopeFilter.equals("Fora de scope") && !site.isInScope()))
                    .toList();

            fireTableDataChanged();
        }
    }

    private static class ScopeCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel label) {
                String text = (String) value;
                if ("Em scope".equals(text)) {
                    label.setForeground(SCOPE_IN_COLOR);
                    label.setText("● Em scope");
                } else if ("Fora de scope".equals(text)) {
                    label.setForeground(SCOPE_OUT_COLOR);
                    label.setText("○ Fora de scope");
                }
                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                if (isSelected) {
                    label.setBackground(new Color(0xECFDF5));
                } else {
                    label.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }

    private static class DateCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel label) {
                label.setForeground(TEXT_MUTED);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                if (isSelected) {
                    label.setBackground(new Color(0xECFDF5));
                } else {
                    label.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }
}