package presenter;

import model.SimSale;
import model.SimShopModel;
import view.SimShopFrame;
import view.SimShopView;

import java.util.List;

public class SimShopPresenter implements SimShopListener {
    private final SimShopModel model;
    private final SimShopView view;

    public SimShopPresenter(SimShopModel model, SimShopView view) {
        this.model = model;
        this.view = view;
        refreshAll();
    }

    @Override
    public void onAdd() {
        String[] fields = view.formValues();
        String tariff = (view instanceof SimShopFrame frame) ? frame.formTariff() : "";

        String error = model.tryAdd(
                fields[0], // ФИО
                fields[1], // Серия паспорта
                fields[2], // Номер паспорта
                fields[3], // Код подразделения
                fields[4], // Телефон
                fields[5], // Дата оформления
                tariff     // Тариф
        );

        if (error != null) {
            view.showError(error);
            return;
        }

        view.clearError();
        if (view instanceof SimShopFrame frame) {
            frame.clearForm();
        }
        refreshAll();
    }

    @Override
    public void onFilterChanged() {
        refreshAll();
    }

    @Override
    public void onPeriodChanged() {
        List<SimSale> currentList = getFilteredList();
        view.showPeriodCount(model.countPeriod(currentList, view.statPeriod()));
    }

    @Override
    public void onStatTariffChanged() {
        List<SimSale> currentList = getFilteredList();
        view.showTariffRevenue(model.revenueByTariff(currentList, view.statTariff()));
    }

    private void refreshAll() {
        List<SimSale> all = model.filtered("Все", "");
        List<SimSale> filtered = getFilteredList();

        view.showTable(filtered);
        view.showStatus(
                filtered.size(),
                all.size(),
                model.revenue(filtered),
                model.average(filtered)
        );
        view.showUnique(model.uniqueClients(filtered));
        view.showPeriodCount(model.countPeriod(filtered, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(filtered, view.statTariff()));
        view.showTop3(model.top3(filtered));
    }

    private List<SimSale> getFilteredList() {
        return model.filtered(view.filterTariff(), view.filterName());
    }
}
