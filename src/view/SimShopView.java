package view;

import model.SimSale;
import java.util.List;

public interface SimShopView {
    String[] formValues(); // 6 полей формы в порядке макета
    String filterTariff();
    String filterName();
    String statPeriod();
    String statTariff();

    void showTable(List<SimSale> list);
    void showStatus(int shown, int total, int revenue, String average);
    void showPeriodCount(int n);
    void showTariffRevenue(int sum);
    void showTop3(List<String> lines);
    void showUnique(int n);
    void showError(String message);
    void clearError();
}
