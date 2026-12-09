package view;

import model.SimSale;
import presenter.SimShopListener;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class SimShopFrame extends JFrame implements SimShopView {
    private static final String[] TARIFFS = {"Старт", "Оптимум", "Безлим", "Премиум"};
    private static final String[] FILTER_TARIFFS = {"Все", "Старт", "Оптимум", "Безлим", "Премиум"};
    private static final String[] PERIODS = {"День", "Неделя", "Месяц", "Год"};

    // Поля формы
    private final JTextField fullNameField = new JTextField(18);
    private final JTextField seriesField = new JTextField(6);
    private final JTextField numberField = new JTextField(8);
    private final JTextField codeField = new JTextField(7);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField dateField = new JTextField("03.12.2026", 9);
    private final JComboBox<String> formTariffBox = new JComboBox<>(TARIFFS);
    private final JButton addButton = new JButton("Оформить");
    private final JLabel errorLabel = new JLabel(" ");

    // Поля фильтрации
    private final JComboBox<String> filterTariffBox = new JComboBox<>(FILTER_TARIFFS);
    private final JTextField filterNameField = new JTextField(18);

    // Таблица журнала
    private final SimSaleTableModel tableModel = new SimSaleTableModel();
    private final JTable table = new JTable(tableModel);

    // Карточки статистики
    private final JComboBox<String> periodBox = new JComboBox<>(PERIODS);
    private final JLabel periodCountLabel = new JLabel("0", SwingConstants.CENTER);

    private final JComboBox<String> statTariffBox = new JComboBox<>(TARIFFS);
    private final JLabel tariffRevenueLabel = new JLabel("0 ₽", SwingConstants.CENTER);

    private final DefaultListModel<String> top3Model = new DefaultListModel<>();
    private final JList<String> top3List = new JList<>(top3Model);

    // Строка состояния
    private final JLabel statusLabel = new JLabel();
    private int lastShown = 0;
    private int lastTotal = 0;
    private int lastRevenue = 0;
    private String lastAverage = "—";
    private int lastUnique = 0;

    private SimShopListener listener;

    public SimShopFrame() {
        super("Салон связи. Оформление SIM-карт");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 640));

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        setContentPane(root);

        root.add(createTopPanel(), BorderLayout.NORTH);
        root.add(createCenterPanel(), BorderLayout.CENTER);
        root.add(createRightPanel(), BorderLayout.EAST);
        root.add(createBottomPanel(), BorderLayout.SOUTH);

        refreshStatusText();
        bindEvents();
        pack();
        setLocationRelativeTo(null);
    }

    public void setListener(SimShopListener listener) {
        this.listener = listener;
    }

    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout(6, 6));

        // Панель формы (2 строки, чтобы поля не выходили за пределы окна)
        JPanel formContainer = new JPanel(new BorderLayout(4, 4));
        formContainer.setBorder(new TitledBorder("Оформление SIM-карты"));

        JPanel rows = new JPanel(new GridLayout(2, 1, 0, 2));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        row1.add(new JLabel("ФИО:"));
        row1.add(fullNameField);
        row1.add(new JLabel("Серия:"));
        row1.add(seriesField);
        row1.add(new JLabel("Номер:"));
        row1.add(numberField);
        row1.add(new JLabel("Код подр.:"));
        row1.add(codeField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        row2.add(new JLabel("Телефон:"));
        row2.add(phoneField);
        row2.add(new JLabel("Дата:"));
        row2.add(dateField);
        row2.add(new JLabel("Тариф:"));
        row2.add(formTariffBox);
        row2.add(addButton);

        rows.add(row1);
        rows.add(row2);

        errorLabel.setForeground(Color.RED);
        errorLabel.setBorder(new EmptyBorder(0, 6, 2, 6));

        formContainer.add(rows, BorderLayout.CENTER);
        formContainer.add(errorLabel, BorderLayout.SOUTH);

        // Панель фильтров
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBorder(new TitledBorder("Фильтры"));
        filterPanel.add(new JLabel("Тариф:"));
        filterPanel.add(filterTariffBox);
        filterPanel.add(new JLabel("ФИО содержит:"));
        filterPanel.add(filterNameField);

        top.add(formContainer, BorderLayout.NORTH);
        top.add(filterPanel, BorderLayout.SOUTH);
        return top;
    }

    private JScrollPane createCenterPanel() {
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(65);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new TitledBorder("Журнал оформлений"));
        return scrollPane;
    }

    private JPanel createRightPanel() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(240, 0));

        // Карточка 1: Оформлено за период
        JPanel periodCard = new JPanel(new BorderLayout(4, 4));
        periodCard.setBorder(new TitledBorder("Оформлено за период"));
        JPanel periodComboWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        periodComboWrap.add(periodBox);
        periodCard.add(periodComboWrap, BorderLayout.NORTH);
        periodCountLabel.setFont(periodCountLabel.getFont().deriveFont(Font.BOLD, 18f));
        periodCard.add(periodCountLabel, BorderLayout.CENTER);

        // Карточка 2: Выручка по тарифу
        JPanel tariffCard = new JPanel(new BorderLayout(4, 4));
        tariffCard.setBorder(new TitledBorder("Выручка по тарифу"));
        JPanel tariffComboWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        tariffComboWrap.add(statTariffBox);
        tariffCard.add(tariffComboWrap, BorderLayout.NORTH);
        tariffRevenueLabel.setFont(tariffRevenueLabel.getFont().deriveFont(Font.BOLD, 18f));
        tariffCard.add(tariffRevenueLabel, BorderLayout.CENTER);

        // Карточка 3: Топ-3 тарифа
        JPanel top3Card = new JPanel(new BorderLayout(4, 4));
        top3Card.setBorder(new TitledBorder("Топ-3 тарифа"));
        top3List.setFocusable(false);
        top3Card.add(new JScrollPane(top3List), BorderLayout.CENTER);

        right.add(periodCard);
        right.add(Box.createVerticalStrut(8));
        right.add(tariffCard);
        right.add(Box.createVerticalStrut(8));
        right.add(top3Card);
        return right;
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        bottom.setBorder(BorderFactory.createEtchedBorder());
        bottom.add(statusLabel);
        return bottom;
    }

    private void bindEvents() {
        addButton.addActionListener(e -> {
            if (listener != null) {
                listener.onAdd();
            }
        });

        filterTariffBox.addActionListener(e -> {
            if (listener != null) {
                listener.onFilterChanged();
            }
        });

        filterNameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                notifyFilterChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                notifyFilterChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                notifyFilterChanged();
            }

            private void notifyFilterChanged() {
                if (listener != null) {
                    listener.onFilterChanged();
                }
            }
        });

        periodBox.addActionListener(e -> {
            if (listener != null) {
                listener.onPeriodChanged();
            }
        });

        statTariffBox.addActionListener(e -> {
            if (listener != null) {
                listener.onStatTariffChanged();
            }
        });
    }

    public String formTariff() {
        return (String) formTariffBox.getSelectedItem();
    }

    public void clearForm() {
        fullNameField.setText("");
        seriesField.setText("");
        numberField.setText("");
        codeField.setText("");
        phoneField.setText("");
        dateField.setText("03.12.2026");
        formTariffBox.setSelectedIndex(0);
    }

    @Override
    public String[] formValues() {
        return new String[]{
                fullNameField.getText(),
                seriesField.getText(),
                numberField.getText(),
                codeField.getText(),
                phoneField.getText(),
                dateField.getText()
        };
    }

    @Override
    public String filterTariff() {
        return (String) filterTariffBox.getSelectedItem();
    }

    @Override
    public String filterName() {
        return filterNameField.getText();
    }

    @Override
    public String statPeriod() {
        return (String) periodBox.getSelectedItem();
    }
    @Override
    public String statTariff() {
        return (String) statTariffBox.getSelectedItem();
    }
    @Override
    public void showTable(List<SimSale> list) {
        tableModel.setSales(list);
    }
    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        this.lastShown = shown;
        this.lastTotal = total;
        this.lastRevenue = revenue;
        this.lastAverage = (average != null && !average.isBlank()) ? average : "—";
        refreshStatusText();
    }
    @Override
    public void showUnique(int n) {
        this.lastUnique = n;
        refreshStatusText();
    }
    private void refreshStatusText() {
        statusLabel.setText(String.format(
                "Показано %d из %d  |  Выручка: %d ₽  |  Средний чек: %s  |  Уникальных клиентов: %d",
                lastShown, lastTotal, lastRevenue, lastAverage, lastUnique
        ));
    }
    @Override
    public void showPeriodCount(int n) {
        periodCountLabel.setText(String.valueOf(n));
    }
    @Override
    public void showTariffRevenue(int sum) {
        tariffRevenueLabel.setText(sum + " ₽");
    }
    @Override
    public void showTop3(List<String> lines) {
        top3Model.clear();
        if (lines != null) {
            for (String line : lines) {
                top3Model.addElement(line);
            }
        }
    }
    @Override
    public void showError(String message) {
        errorLabel.setText((message != null && !message.isBlank()) ? message : " ");
    }
    @Override
    public void clearError() {
        errorLabel.setText(" ");
    }
}