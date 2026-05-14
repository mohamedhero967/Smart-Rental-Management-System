package com.example.srms.controllers;

import com.example.srms.models.*; // تأكد أن لديك كلاس اسمه Notification في هذا الـ Package
import com.example.srms.utils.ApiClient;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.FileOutputStream;
import java.util.stream.Collectors;

public class AdminController {

    // --- مديول إدارة العقارات (Properties) ---
    @FXML private TableView<Property> propertyTable;
    @FXML private TableColumn<Property, Integer> propIdCol;
    @FXML private TableColumn<Property, String> propTitleCol;
    @FXML private TableColumn<Property, String> propTypeCol;
    @FXML private TableColumn<Property, Double> propPriceCol;
    @FXML private TableColumn<Property, String> propStatusCol;

    @FXML private TextField propTitleField;
    @FXML private ComboBox<String> propTypeBox;
    @FXML private TextField propPriceField;
    @FXML private ComboBox<String> propStatusBox;


    @FXML private TextField tenantNameField;
    @FXML private TextField tenantEmailField;
    @FXML private PasswordField tenantPasswordField;

    // --- مديول إدارة العقود (Contracts) ---
    @FXML private TableView<Contract> contractTable;
    @FXML private TableColumn<Contract, Integer> contractIdCol;
    @FXML private TableColumn<Contract, Integer> contractTenantCol;
    @FXML private TableColumn<Contract, Integer> contractPropCol;
    @FXML private TableColumn<Contract, String> contractStartCol;
    @FXML private TableColumn<Contract, String> contractEndCol;
    @FXML private TableColumn<Contract, Double> contractAmountCol;

    @FXML private ComboBox<Tenant> contractTenantBox;
    @FXML private ComboBox<Property> contractPropertyBox;
    @FXML private TextField contractMonthsField;

    // --- مديول إدارة المدفوعات (Payments) ---
    @FXML private TableView<Payment> paymentTable;
    @FXML private TableColumn<Payment, Integer> payIdCol;
    @FXML private TableColumn<Payment, Integer> payContractCol;
    @FXML private TableColumn<Payment, Double> payAmountCol;
    @FXML private TableColumn<Payment, String> payMethodCol;
    @FXML private TableColumn<Payment, String> payDateCol;

    @FXML private ComboBox<Integer> paymentContractBox;
    @FXML private ComboBox<String> paymentMethodBox;

    // --- مديول التنبيهات (Notifications) ---
    @FXML private TableView<com.example.srms.models.Notification> notificationTable;
    @FXML private TableColumn<com.example.srms.models.Notification, Integer> notifIdCol;
    @FXML private TableColumn<com.example.srms.models.Notification, String> notifMessageCol;
    @FXML private TableColumn<com.example.srms.models.Notification, String> notifDateCol;

    // --- مديول الإحصائيات (Dashboard) ---
    @FXML private PieChart statusChart;
    @FXML private Label totalIncomeLabel;
    @FXML private Label totalPropertiesLabel;

    // --- مديول التقارير (Reports) ---
    @FXML private ComboBox<Integer> reportContractBox;

    // قوائم البيانات
    private final ObservableList<Property> propertyList = FXCollections.observableArrayList();
    private final ObservableList<Contract> contractList = FXCollections.observableArrayList();
    private final ObservableList<Payment> paymentList = FXCollections.observableArrayList();
    private final ObservableList<Tenant> tenantList = FXCollections.observableArrayList();
    private final ObservableList<com.example.srms.models.Notification> notificationList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        populateComboBoxes();
        refreshAllData();
    }

    private void setupTableColumns() {
        // أعمدة العقارات
        propIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        propTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        propTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        propPriceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerMonth"));
        propStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        // أعمدة العقود
        contractIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        contractTenantCol.setCellValueFactory(new PropertyValueFactory<>("tenantId"));
        contractPropCol.setCellValueFactory(new PropertyValueFactory<>("propertyId"));
        contractStartCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        contractEndCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        contractAmountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        // أعمدة المدفوعات
        payIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        payContractCol.setCellValueFactory(new PropertyValueFactory<>("contractId"));
        payAmountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        payMethodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        payDateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));

        // أعمدة التنبيهات (تصحيح وضع الكود هنا)
        notifIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        notifMessageCol.setCellValueFactory(new PropertyValueFactory<>("message"));
        notifDateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
    }

    private void populateComboBoxes() {
        propTypeBox.setItems(FXCollections.observableArrayList("APARTMENT", "VILLA", "SHOP"));
        propStatusBox.setItems(FXCollections.observableArrayList("AVAILABLE", "RENTED", "MAINTENANCE"));
        paymentMethodBox.setItems(FXCollections.observableArrayList("CASH", "VISA", "WALLET"));
    }

    @FXML
    public void refreshAllData() {
        loadProperties();
        loadTenants();
        loadContracts();
        loadPayments();
        loadNotifications(); // استدعاء جلب التنبيهات عند كل تحديث
    }

    // --- تحميل البيانات من الـ API ---

    private void loadProperties() {
        ApiClient.getRequest("/properties").thenAccept(json -> Platform.runLater(() -> {
            propertyList.clear();
            contractPropertyBox.getItems().clear();
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Property p = new Property(obj.getInt("id"), obj.getString("title"), obj.getString("type"), obj.getDouble("pricePerMonth"), obj.getString("status"));
                propertyList.add(p);
                if ("AVAILABLE".equals(p.getStatus())) contractPropertyBox.getItems().add(p);
            }
            propertyTable.setItems(propertyList);
            updateDashboard();
        }));
    }


    private void loadContracts() {
        ApiClient.getRequest("/contracts").thenAccept(json -> Platform.runLater(() -> {
            contractList.clear();
            paymentContractBox.getItems().clear();
            reportContractBox.getItems().clear();
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Contract c = new Contract(obj.getInt("id"), obj.getInt("tenantId"), obj.getInt("propertyId"), obj.getString("startDate"), obj.getString("endDate"), obj.getDouble("totalAmount"), obj.optBoolean("isSigned", false));
                contractList.add(c);
                paymentContractBox.getItems().add(c.getId());
                reportContractBox.getItems().add(c.getId());
            }
            contractTable.setItems(contractList);
            updateDashboard();
        }));
    }

    private void loadPayments() {
        ApiClient.getRequest("/payments").thenAccept(json -> {
            System.out.println("الرد القادم من السيرفر (Payments): " + json); // دي عشان نعرف المشكلة فين

            if (json == null || json.trim().isEmpty() || !json.startsWith("[")) {
                System.err.println("السيرفر لم يرسل قائمة بيانات صحيحة.");
                return;
            }

            Platform.runLater(() -> {
                paymentList.clear();
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    paymentList.add(new Payment(
                            obj.getInt("id"),
                            obj.getInt("contractId"),
                            obj.getDouble("amount"),
                            obj.getString("paymentMethod"),
                            obj.getString("paymentDate")
                    ));
                }
                paymentTable.setItems(paymentList);
                updateDashboard();
            });
        }).exceptionally(ex -> {
            System.err.println("فشل الاتصال بالسيرفر: " + ex.getMessage());
            return null;
        });
    }
    @FXML
    public void loadNotifications() {
        ApiClient.getRequest("/notifications").thenAccept(json -> Platform.runLater(() -> {
            try {
                // التأكد أن النص يبدأ بـ [ (Array) وليس { (Object)
                if (json.trim().startsWith("[")) {
                    notificationList.clear();
                    JSONArray arr = new JSONArray(json);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        notificationList.add(new Notification(
                                obj.getInt("id"),
                                obj.getString("message"),
                                obj.getString("createdAt")
                        ));
                    }
                    notificationTable.setItems(notificationList);
                } else {
                    System.err.println("السيرفر أرسل بيانات غير متوقعة: " + json);
                }
            } catch (Exception e) {
                System.err.println("خطأ في معالجة التنبيهات: " + e.getMessage());
            }
        })).exceptionally(ex -> {
            System.err.println("فشل الاتصال بالسيرفر: " + ex.getMessage());
            return null;
        });
    }

    // --- العمليات (Add, Update, Delete) ---

    @FXML
    public void addProperty() {
        try {
            JSONObject json = new JSONObject();
            json.put("title", propTitleField.getText());
            json.put("type", propTypeBox.getValue());
            json.put("pricePerMonth", Double.parseDouble(propPriceField.getText()));
            json.put("status", propStatusBox.getValue());

            ApiClient.postRequest("/properties/add", json.toString()).thenAccept(res -> Platform.runLater(() -> {
                refreshAllData();
                clearPropertyFields();
                showNotification("نجاح", "تم إضافة العقار");
            }));
        } catch (Exception e) { showNotification("خطأ", "بيانات غير صحيحة"); }
    }

    @FXML public void updateProperty() {
        Property selected = propertyTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        JSONObject json = new JSONObject();
        json.put("title", propTitleField.getText().isEmpty() ? selected.getTitle() : propTitleField.getText());
        json.put("type", propTypeBox.getValue() == null ? selected.getType() : propTypeBox.getValue());
        json.put("pricePerMonth", propPriceField.getText().isEmpty() ? selected.getPricePerMonth() : Double.parseDouble(propPriceField.getText()));
        json.put("status", propStatusBox.getValue() == null ? selected.getStatus() : propStatusBox.getValue());
        ApiClient.putRequest("/properties/update/" + selected.getId(), json.toString()).thenAccept(res -> Platform.runLater(this::refreshAllData));
    }

    @FXML public void deleteProperty() {
        Property selected = propertyTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        ApiClient.deleteRequest("/properties/delete/" + selected.getId()).thenAccept(res -> Platform.runLater(this::refreshAllData));
    }

    @FXML public void issueContract() {
        Tenant tenant = contractTenantBox.getValue();
        Property property = contractPropertyBox.getValue();
        String months = contractMonthsField.getText();
        if (tenant == null || property == null || months.isEmpty()) return;
        String endpoint = "/contracts/create?tenantId=" + tenant.getId() + "&propertyId=" + property.getId() + "&months=" + months;
        ApiClient.postRequestParams(endpoint).thenAccept(res -> Platform.runLater(this::refreshAllData));
    }

    @FXML public void executePayment() {
        Integer contractId = paymentContractBox.getValue();
        String method = paymentMethodBox.getValue();
        if (contractId == null || method == null) return;
        String endpoint = "/payments/process?contractId=" + contractId + "&method=" + method;
        ApiClient.postRequestParams(endpoint).thenAccept(res -> Platform.runLater(this::refreshAllData));
    }

    // --- التقارير والإحصائيات ---

    private void updateDashboard() {
        Platform.runLater(() -> {
            long available = propertyList.stream().filter(p -> "AVAILABLE".equals(p.getStatus())).count();
            long rented = propertyList.stream().filter(p -> "RENTED".equals(p.getStatus())).count();
            double totalIncome = paymentList.stream().mapToDouble(Payment::getAmount).sum();
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                    new PieChart.Data("متاح (" + available + ")", available),
                    new PieChart.Data("مؤجر (" + rented + ")", rented)
            );
            statusChart.setData(pieData);
            totalIncomeLabel.setText("إجمالي الدخل: " + totalIncome + " ج.م");
            totalPropertiesLabel.setText("إجمالي العقارات: " + propertyList.size());
        });
    }

    @FXML
    public void exportAvailablePropertiesReport() {
        String path = "Properties_Report.pdf";
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(path));
            document.open();
            document.add(new Paragraph("Smart Rental - Available Properties"));
            PdfPTable table = new PdfPTable(4);
            table.addCell("ID"); table.addCell("Title"); table.addCell("Type"); table.addCell("Price");
            for (Property p : propertyList) {
                if ("AVAILABLE".equals(p.getStatus())) {
                    table.addCell(String.valueOf(p.getId())); table.addCell(p.getTitle());
                    table.addCell(p.getType()); table.addCell(String.valueOf(p.getPricePerMonth()));
                }
            }
            document.add(table); document.close();
            showNotification("نجاح", "تم حفظ التقرير باسم: " + path);
        } catch (Exception e) { showNotification("خطأ", e.getMessage()); }
    }

    @FXML
    public void exportFinancialReport() {
        String path = "Financial_Report.pdf";
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(path));
            document.open();
            document.add(new Paragraph("Financial Report"));
            PdfPTable table = new PdfPTable(3);
            table.addCell("Contract ID"); table.addCell("Method"); table.addCell("Amount");
            for (Payment pay : paymentList) {
                table.addCell(String.valueOf(pay.getContractId())); table.addCell(pay.getPaymentMethod());
                table.addCell(String.valueOf(pay.getAmount()));
            }
            document.add(table); document.close();
            showNotification("نجاح", "تم حفظ التقرير المالي");
        } catch (Exception e) { showNotification("خطأ", e.getMessage()); }
    }

    @FXML
    public void exportSingleContract() {
        Integer selectedContractId = reportContractBox.getValue();
        if (selectedContractId == null) {
            showNotification("تنبيه", "اختر رقم العقد");
            return;
        }
        showNotification("نجاح", "تم استخراج العقد رقم " + selectedContractId);
    }

    private void clearPropertyFields() { propTitleField.clear(); propPriceField.clear(); }

    private void showNotification(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    @FXML
    public void handleAddTenant() {
        String name = tenantNameField.getText();
        String email = tenantEmailField.getText();
        String pass = tenantPasswordField.getText();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            showNotification("تنبيه", "يرجى ملء جميع بيانات المستأجر");
            return;
        }

        JSONObject json = new JSONObject();
        json.put("username", name);
        json.put("email", email);
        json.put("password", pass);
        json.put("role", "TENANT");

        ApiClient.postRequest("/tenants/add", json.toString()).thenAccept(res -> {
            Platform.runLater(() -> {
                showNotification("نجاح", "تم إضافة المستأجر بنجاح");
                tenantNameField.clear();
                tenantEmailField.clear();
                tenantPasswordField.clear();
                refreshAllData(); // عشان يظهر في الـ ComboBox بتاع العقود
            });
        }).exceptionally(ex -> {
            System.err.println("Error: " + ex.getMessage());
            return null;
        });
    }
    private void loadTenants() {
        ApiClient.getRequest("/tenants").thenAccept(json -> Platform.runLater(() -> {
            tenantList.clear();
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Tenant t = new Tenant(obj.getInt("id"), obj.getString("username"), obj.getString("email"));
                tenantList.add(t);
            }
            // ربط القائمة بالـ ComboBox
            contractTenantBox.setItems(tenantList);
        }));
    }
}