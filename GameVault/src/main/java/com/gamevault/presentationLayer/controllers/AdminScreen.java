package com.gamevault.presentationLayer.controllers;

import com.gamevault.logicLayer.AdminService;
import com.gamevault.logicLayer.AuthService;
import com.gamevault.models.Product;
import com.gamevault.models.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class AdminScreen {

    private final AdminService admin = AdminService.getInstance();
    private BorderPane root;
    private VBox contentArea;
    private Button btnDash, btnProducts, btnUsers, btnOrders;

    public Parent getRoot() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #0f0f1a;");
        root.setTop(buildTopBar());
        root.setLeft(buildSidebar());
        contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: #0f0f1a;");
        root.setCenter(contentArea);
        showDashboard();
        return root;
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("🎮 GameVault");
        logo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #6c63ff;");

        Label adminBadge = new Label("ADMIN");
        adminBadge.getStyleClass().add("badge-orange");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label user = new Label("👤 " + AuthService.getCurrentUser().getFullName());
        user.setStyle("-fx-text-fill: #8888aa;");

        Button btnLogout = new Button("Logout");
        btnLogout.getStyleClass().addAll("btn-secondary", "btn-small");
        btnLogout.setOnAction(e -> { AuthService.logout(); MainApp.showLoginScreen(); });

        bar.getChildren().addAll(logo, adminBadge, spacer, user, btnLogout);
        return bar;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(210);
        sidebar.setPadding(new Insets(20, 0, 20, 0));

        btnDash     = navBtn("📊  Dashboard",  e -> { showDashboard();    activate(btnDash); });
        btnProducts = navBtn("🎮  Products",   e -> { showProductsMgmt(); activate(btnProducts); });
        btnUsers    = navBtn("👥  Customers",  e -> { showUsersPanel();   activate(btnUsers); });
        btnOrders   = navBtn("📦  Orders",     e -> { showOrdersPanel();  activate(btnOrders); });

        activate(btnDash);
        sidebar.getChildren().addAll(btnDash, btnProducts, btnUsers, btnOrders);
        return sidebar;
    }

    private Button navBtn(String text, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setOnAction(handler);
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private void activate(Button active) {
        for (Button b : new Button[]{btnDash, btnProducts, btnUsers, btnOrders}) {
            b.getStyleClass().removeAll("nav-button-active");
            b.getStyleClass().add("nav-button");
        }
        active.getStyleClass().add("nav-button-active");
    }

    // ── Dashboard ──────────────────────────────────────────────
    private void showDashboard() {
        contentArea.getChildren().clear();
        var stats = admin.getDashboardStats();

        VBox page = new VBox(24);
        page.setPadding(new Insets(28));

        Label title = new Label("📊 Dashboard");
        title.getStyleClass().add("section-title");

        Label sub = new Label("GameVault Admin Overview");
        sub.setStyle("-fx-text-fill: #8888aa;");

        // Stat cards
        HBox cards = new HBox(16);
        cards.setAlignment(Pos.CENTER_LEFT);

        cards.getChildren().addAll(
            statCard("Total Products",  String.valueOf(stats.totalProducts()),  "#6c63ff"),
            statCard("Customers",       String.valueOf(stats.totalCustomers()),  "#00d4aa"),
            statCard("Completed Orders",String.valueOf(stats.totalOrders()),    "#f0a500"),
            statCard("Revenue",         stats.getFormattedRevenue(),            "#ff6b6b"),
            statCard("Low Stock Items", String.valueOf(stats.lowStockCount()),  "#ff4757")
        );

        // Quick actions
        Label actTitle = new Label("Quick Actions");
        actTitle.getStyleClass().add("section-title");

        HBox actions = new HBox(14);
        Button btnAddProd = new Button("+ Add New Product");
        btnAddProd.getStyleClass().add("btn-primary");
        btnAddProd.setOnAction(e -> { showProductsMgmt(); activate(btnProducts); });

        Button btnViewUsers = new Button("View All Customers");
        btnViewUsers.getStyleClass().add("btn-secondary");
        btnViewUsers.setOnAction(e -> { showUsersPanel(); activate(btnUsers); });

        Button btnViewOrders = new Button("View All Orders");
        btnViewOrders.getStyleClass().add("btn-secondary");
        btnViewOrders.setOnAction(e -> { showOrdersPanel(); activate(btnOrders); });

        actions.getChildren().addAll(btnAddProd, btnViewUsers, btnViewOrders);

        // Low stock warning
        if (stats.lowStockCount() > 0) {
            Label warning = new Label("⚠  " + stats.lowStockCount() + " product(s) have low stock (≤5 units). Consider restocking.");
            warning.setStyle("-fx-text-fill: #f0a500; -fx-background-color: #f0a50015; " +
                "-fx-padding: 12 16; -fx-background-radius: 8;");
            page.getChildren().add(warning);
        }

        page.getChildren().addAll(title, sub, cards, new Separator(), actTitle, actions);
        contentArea.getChildren().add(page);
    }

    private VBox statCard(String label, String value, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(180);
        card.setPadding(new Insets(20));

        Label val = new Label(value);
        val.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 12px;");

        card.getChildren().addAll(val, lbl);
        return card;
    }

    // ── Products management ────────────────────────────────────
    private void showProductsMgmt() {
        contentArea.getChildren().clear();

        VBox page = new VBox(16);
        page.setPadding(new Insets(24));

        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("🎮 Products Management");
        title.getStyleClass().add("section-title");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnAdd = new Button("+ Add Product");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> showProductForm(null));
        header.getChildren().addAll(title, spacer, btnAdd);

        // Table
        TableView<Product> table = new TableView<>();
        table.getStyleClass().add("table-view");
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getColumns().addAll(List.of(
            col("Name",       p -> p.getName(),            220),
            col("Category",   p -> p.getCategory(),        100),
            col("Platform",   p -> p.getPlatform(),         90),
            col("Price",      p -> p.getFormattedPrice(),  100),
            col("Stock",      p -> p.getStockStatus(),     120),
            col("Rating",     p -> p.getRatingStars(),     100),
            col("Featured",   p -> p.isFeatured() ? "✓" : "", 70)
        ));

        // Action column
        TableColumn<Product, Void> actCol = new TableColumn<>("Actions");
        actCol.setPrefWidth(140);
        actCol.setCellFactory(col -> new TableCell<>() {
            final Button edit = new Button("Edit");
            final Button del  = new Button("Delete");
            { edit.getStyleClass().addAll("btn-secondary","btn-small");
              del.getStyleClass().addAll("btn-danger","btn-small"); }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Product p = getTableView().getItems().get(getIndex());
                HBox box = new HBox(6, edit, del);
                edit.setOnAction(e -> showProductForm(p));
                del.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete \"" + p.getName() + "\"?");
                    confirm.showAndWait().ifPresent(r -> {
                        if (r == ButtonType.OK) {
                            admin.deleteProduct(p.getId());
                            showProductsMgmt();
                        }
                    });
                });
                setGraphic(box);
            }
        });
        table.getColumns().add(actCol);
        table.setItems(FXCollections.observableArrayList(admin.getAllProducts()));

        page.getChildren().addAll(header, table);
        contentArea.getChildren().add(page);
    }

    // ── Product add/edit form ──────────────────────────────────
    private void showProductForm(Product existing) {
        contentArea.getChildren().clear();
        boolean isEdit = existing != null;

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");

        VBox form = new VBox(14);
        form.setPadding(new Insets(24));
        form.setMaxWidth(700);

        Label title = new Label(isEdit ? "✏  Edit Product" : "➕  Add New Product");
        title.getStyleClass().add("section-title");

        TextField tfName   = field("Product Name *");
        TextArea  taDesc   = new TextArea();
        taDesc.setPromptText("Description"); taDesc.setPrefRowCount(3);
        taDesc.getStyleClass().add("text-field");

        ComboBox<String> cbCat  = combo("GAME","CONTROLLER","HEADSET","KEYBOARD","MOUSE","MONITOR","CHAIR","OTHER");
        ComboBox<String> cbPlat = combo("PC","PS5","XBOX","NINTENDO","ALL");
        ComboBox<String> cbGenre = combo("ACTION","RPG","FPS","SPORTS","STRATEGY","HORROR","SIMULATION","OTHER");

        TextField tfPrice  = field("Price (R) *");
        TextField tfStock  = field("Stock *");
        TextField tfPub    = field("Publisher");
        TextField tfYear   = field("Release Year");
        TextField tfRating = field("Rating (0-5)");
        CheckBox cbFeatured = new CheckBox("Featured product");
        cbFeatured.setStyle("-fx-text-fill: #e0e0e0;");

        if (isEdit) {
            tfName.setText(existing.getName());
            taDesc.setText(existing.getDescription());
            cbCat.setValue(existing.getCategory());
            cbPlat.setValue(existing.getPlatform());
            cbGenre.setValue(existing.getGenre());
            tfPrice.setText(String.valueOf(existing.getPrice()));
            tfStock.setText(String.valueOf(existing.getStock()));
            tfPub.setText(existing.getPublisher());
            tfYear.setText(existing.getReleaseYear());
            tfRating.setText(String.valueOf(existing.getRating()));
            cbFeatured.setSelected(existing.isFeatured());
        }

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #ff5555;");
        errorLabel.setVisible(false);

        HBox buttons = new HBox(12);
        Button btnSave   = new Button(isEdit ? "Save Changes" : "Add Product");
        btnSave.getStyleClass().add("btn-primary");
        Button btnCancel = new Button("Cancel");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> { showProductsMgmt(); activate(btnProducts); });
        buttons.getChildren().addAll(btnSave, btnCancel);

        btnSave.setOnAction(e -> {
            try {
                Product p = isEdit ? existing : new Product();
                p.setName(tfName.getText().trim());
                p.setDescription(taDesc.getText().trim());
                p.setCategory(cbCat.getValue());
                p.setPlatform(cbPlat.getValue());
                p.setGenre(cbGenre.getValue());
                p.setPrice(Double.parseDouble(tfPrice.getText().trim()));
                p.setStock(Integer.parseInt(tfStock.getText().trim()));
                p.setPublisher(tfPub.getText().trim());
                p.setReleaseYear(tfYear.getText().trim());
                p.setRating(Double.parseDouble(tfRating.getText().trim()));
                p.setFeatured(cbFeatured.isSelected());

                var result = isEdit ? admin.updateProduct(p) : admin.addProduct(p);
                if (result.success()) { showProductsMgmt(); activate(btnProducts); }
                else { errorLabel.setText(result.message()); errorLabel.setVisible(true); }
            } catch (NumberFormatException ex) {
                errorLabel.setText("Please enter valid numbers for Price, Stock and Rating.");
                errorLabel.setVisible(true);
            }
        });

        form.getChildren().addAll(title,
            makeRow("Name *",       tfName),
            makeRow("Description",  taDesc),
            makeRow("Category *",   cbCat),
            makeRow("Platform *",   cbPlat),
            makeRow("Genre",        cbGenre),
            makeRow("Price (R) *",  tfPrice),
            makeRow("Stock *",      tfStock),
            makeRow("Publisher",    tfPub),
            makeRow("Year",         tfYear),
            makeRow("Rating",       tfRating),
            cbFeatured, errorLabel, buttons);

        scroll.setContent(form);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        contentArea.getChildren().add(scroll);
    }

    // ── Users panel ────────────────────────────────────────────
    private void showUsersPanel() {
        contentArea.getChildren().clear();
        VBox page = new VBox(16);
        page.setPadding(new Insets(24));

        Label title = new Label("👥 Customers");
        title.getStyleClass().add("section-title");

        TableView<User> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        table.getColumns().addAll(List.of(
            ucol("Full Name",   u -> u.getFullName(),   200),
            ucol("Username",    u -> u.getUsername(),   130),
            ucol("Email",       u -> u.getEmail(),      220),
            ucol("Phone",       u -> u.getPhone() != null ? u.getPhone() : "—", 130),
            ucol("Role",        u -> u.getRole(),        90),
            ucol("Joined",      u -> u.getCreatedAt() != null ? u.getCreatedAt().substring(0,10) : "—", 110)
        ));

        table.setItems(FXCollections.observableArrayList(admin.getAllUsers()));
        page.getChildren().addAll(title, table);
        contentArea.getChildren().add(page);
    }

    // ── Orders panel ───────────────────────────────────────────
    private void showOrdersPanel() {
        contentArea.getChildren().clear();
        VBox page = new VBox(16);
        page.setPadding(new Insets(24));

        Label title = new Label("📦 All Orders");
        title.getStyleClass().add("section-title");

        var orders = new com.gamevault.dataLayer.OrderRepository().getAll();

        if (orders.isEmpty()) {
            Label empty = new Label("No orders yet.");
            empty.setStyle("-fx-text-fill: #8888aa;");
            page.getChildren().addAll(title, empty);
        } else {
            page.getChildren().add(title);
            for (var order : orders) {
                VBox card = new VBox(8);
                card.getStyleClass().add("card");
                HBox header = new HBox(16);
                header.setAlignment(Pos.CENTER_LEFT);

                Label oid = new Label("Order #" + order.getId());
                oid.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff;");

                Label status = new Label(order.getStatus());
                status.getStyleClass().add("COMPLETED".equals(order.getStatus()) ? "badge-green" : "badge-orange");

                Label uid = new Label("Customer ID: " + order.getUserId());
                uid.setStyle("-fx-text-fill: #555577; -fx-font-size: 11px;");

                Label date = new Label(order.getCreatedAt() != null ? order.getCreatedAt().substring(0, 16) : "");
                date.setStyle("-fx-text-fill: #555577; -fx-font-size: 11px;");

                Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

                Label total = new Label(order.getFormattedTotal());
                total.setStyle("-fx-text-fill: #00d4aa; -fx-font-weight: bold; -fx-font-size: 15px;");

                header.getChildren().addAll(oid, status, uid, date, sp, total);

                VBox items = new VBox(3);
                for (var item : order.getItems()) {
                    Label il = new Label("  • " + item.getProductName() +
                        "  ×" + item.getQuantity() + "  —  " + item.getFormattedSubtotal());
                    il.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 12px;");
                    items.getChildren().add(il);
                }
                card.getChildren().addAll(header, new Separator(), items);
                page.getChildren().add(card);
            }
        }

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        contentArea.getChildren().add(scroll);
    }

    // ── Helpers ────────────────────────────────────────────────
    private <T> TableColumn<T, String> makeCol(String header, java.util.function.Function<T, String> getter, double w) {
        TableColumn<T, String> c = new TableColumn<>(header);
        c.setCellValueFactory(d -> new SimpleStringProperty(getter.apply(d.getValue())));
        c.setPrefWidth(w);
        return c;
    }

    private TableColumn<Product, String> col(String h, java.util.function.Function<Product, String> g, double w) {
        return this.<Product>makeCol(h, g, w);
    }

    private TableColumn<User, String> ucol(String h, java.util.function.Function<User, String> g, double w) {
        return this.<User>makeCol(h, g, w);
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("text-field");
        return tf;
    }

    private ComboBox<String> combo(String... items) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        cb.setValue(items[0]);
        cb.getStyleClass().add("combo-box");
        return cb;
    }

    private HBox makeRow(String label, javafx.scene.Node input) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #8888aa; -fx-min-width: 120;");
        HBox.setHgrow((Region) input, Priority.ALWAYS);
        row.getChildren().addAll(lbl, input);
        return row;
    }
}
