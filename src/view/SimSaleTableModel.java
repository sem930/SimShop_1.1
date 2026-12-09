package view;

import model.SimSale;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SimSaleTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "№", "Дата", "ФИО", "Телефон", "Тариф", "Цена", "Паспорт"
    };
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private List<SimSale> sales = new ArrayList<>();

    public void setSales(List<SimSale> sales) {
        this.sales = (sales != null) ? new ArrayList<>(sales) : new ArrayList<>();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return sales.size();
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
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        SimSale sale = sales.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> sale.date().format(DATE_FORMATTER);
            case 2 -> sale.fullName();
            case 3 -> sale.phone();
            case 4 -> sale.tariff();
            case 5 -> sale.price();
            case 6 -> sale.passportSeries() + " " + sale.passportNumber();
            default -> "";
        };
    }
}
