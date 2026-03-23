package com.gamevault.presentationLayer.controllers;

import com.gamevault.logicLayer.AuthService;
import com.gamevault.logicLayer.StoreService;
import com.gamevault.models.Product;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

import java.util.List;

public class StoreScreen {

    private final StoreService store = StoreService.getInstance();
    private final AuthService  auth  = AuthService.getInstance();

    private BorderPane root;
    private VBox       contentArea;
    private Label      cartBadge;
    private Button     btnStore, btnCart, btnOrders, btnProfile;

    public Parent getRoot() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #0f0f1a;");
        root.setTop(buildTopBar());
        root.setLeft(buildSidebar());

        contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: #0f0f1a;");
        root.setCenter(contentArea);

        showStorePage();
        return root;
    }

    // ── Top bar ────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("🎮 GameVault");
        logo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #6c63ff;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label user = new Label("👤 " + AuthService.getCurrentUser().getFullName());
        user.setStyle("-fx-text-fill: #8888aa;");

        Button btnLogout = new Button("Logout");
        btnLogout.getStyleClass().addAll("btn-secondary", "btn-small");
        btnLogout.setOnAction(e -> { AuthService.logout(); MainApp.showLoginScreen(); });

        bar.getChildren().addAll(logo, spacer, user, btnLogout);
        return bar;
    }

    // ── Sidebar ────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(210);
        sidebar.setPadding(new Insets(20, 0, 20, 0));

        btnStore   = navBtn("🏪  Store",        e -> { showStorePage();   activate(btnStore); });
        btnCart    = navBtn("🛒  Cart",          e -> { showCartPage();    activate(btnCart); });
        btnOrders  = navBtn("📦  My Orders",    e -> { showOrdersPage();  activate(btnOrders); });
        btnProfile = navBtn("👤  Profile",      e -> { showProfilePage(); activate(btnProfile); });

        cartBadge = new Label("0");
        cartBadge.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white; " +
            "-fx-background-radius: 20; -fx-padding: 1 6; -fx-font-size: 10px;");
        cartBadge.setVisible(false);

        activate(btnStore);
        sidebar.getChildren().addAll(btnStore, btnCart, btnOrders, btnProfile);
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
        for (Button b : new Button[]{btnStore, btnCart, btnOrders, btnProfile}) {
            b.getStyleClass().removeAll("nav-button-active");
            b.getStyleClass().add("nav-button");
        }
        active.getStyleClass().add("nav-button-active");
    }

    private void updateCartBadge() {
        int count = store.getCartItemCount();
        btnCart.setText("🛒  Cart" + (count > 0 ? " (" + count + ")" : ""));
    }

    // ── Store page ─────────────────────────────────────────────
    private void showStorePage() {
        contentArea.getChildren().clear();

        // Filter bar
        HBox filters = new HBox(12);
        filters.setPadding(new Insets(20, 24, 0, 24));
        filters.setAlignment(Pos.CENTER_LEFT);

        TextField tfSearch = new TextField();
        tfSearch.setPromptText("🔍  Search games, gear...");
        tfSearch.setPrefWidth(250);
        tfSearch.getStyleClass().add("text-field");

        ComboBox<String> cbCategory = combo("Category", "ALL","GAME","CONTROLLER","HEADSET","KEYBOARD","MOUSE","MONITOR","CHAIR");
        ComboBox<String> cbPlatform = combo("Platform", "ALL","PC","PS5","XBOX","NINTENDO");
        ComboBox<String> cbGenre    = combo("Genre",    "ALL","ACTION","RPG","FPS","SPORTS","STRATEGY","HORROR","SIMULATION");
        ComboBox<String> cbSort     = combo("Sort By",  "NAME","PRICE_ASC","PRICE_DESC","RATING","NEWEST");

        Button btnSearch = new Button("Search");
        btnSearch.getStyleClass().add("btn-primary");

        Button btnClear = new Button("Clear");
        btnClear.getStyleClass().add("btn-secondary");

        filters.getChildren().addAll(tfSearch, cbCategory, cbPlatform, cbGenre, cbSort, btnSearch, btnClear);

        // Product grid
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        FlowPane grid = new FlowPane(16, 16);
        grid.setPadding(new Insets(20, 24, 24, 24));
        scroll.setContent(grid);

        Runnable loadProducts = () -> {
            List<Product> products = store.searchProducts(
                tfSearch.getText(),
                cbCategory.getValue(),
                cbPlatform.getValue(),
                cbGenre.getValue(),
                0,
                cbSort.getValue()
            );
            grid.getChildren().clear();
            if (products.isEmpty()) {
                Label empty = new Label("No products found. Try adjusting your filters.");
                empty.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 14px;");
                grid.getChildren().add(empty);
            } else {
                for (Product p : products) {
                    grid.getChildren().add(buildProductCard(p));
                }
            }
        };

        btnSearch.setOnAction(e -> loadProducts.run());
        btnClear.setOnAction(e -> {
            tfSearch.clear();
            cbCategory.setValue("ALL");
            cbPlatform.setValue("ALL");
            cbGenre.setValue("ALL");
            cbSort.setValue("NAME");
            loadProducts.run();
        });
        tfSearch.setOnAction(e -> loadProducts.run());

        loadProducts.run();
        contentArea.getChildren().addAll(filters, scroll);
    }

    private VBox buildProductCard(Product p) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card-hover");
        card.setPrefWidth(220);
        card.setMaxWidth(220);

        // Category/platform badges
        HBox badges = new HBox(6);
        Label catBadge = new Label(p.getCategory());
        catBadge.getStyleClass().add("badge-purple");
        Label platBadge = new Label(p.getPlatform());
        platBadge.getStyleClass().add("badge-purple");
        badges.getChildren().addAll(catBadge, platBadge);

        Label name = new Label(p.getName());
        name.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff; -fx-font-size: 13px;");
        name.setWrapText(true);

        Label publisher = new Label(p.getPublisher() + "  " + (p.getReleaseYear() != null ? p.getReleaseYear() : ""));
        publisher.setStyle("-fx-text-fill: #555577; -fx-font-size: 11px;");

        Label rating = new Label(p.getRatingStars() + "  " + p.getRating());
        rating.getStyleClass().add("rating-label");

        Label price = new Label(p.getFormattedPrice());
        price.getStyleClass().add("price-label");

        // Stock badge
        Label stock = new Label(p.getStockStatus());
        stock.getStyleClass().add(p.isInStock() ?
            (p.isLowStock() ? "badge-orange" : "badge-green") : "badge-red");

        Button btnAdd = new Button(p.isInStock() ? "Add to Cart" : "Out of Stock");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setDisable(!p.isInStock());

        btnAdd.setOnAction(e -> {
            store.addToCart(p.getId(), 1);
            updateCartBadge();
            showAlert("Added!", p.getName() + " added to your cart.", Alert.AlertType.INFORMATION);
        });

        card.getChildren().addAll(badges, name, publisher, rating, price, stock, btnAdd);
        return card;
    }

    // ── Cart page ──────────────────────────────────────────────
    private void showCartPage() {
        contentArea.getChildren().clear();

        VBox page = new VBox(20);
        page.setPadding(new Insets(24));

        Label title = new Label("🛒 Shopping Cart");
        title.getStyleClass().add("section-title");

        var cartItems = store.getCartItems();

        if (cartItems.isEmpty()) {
            Label empty = new Label("Your cart is empty. Go browse some games! 🎮");
            empty.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 14px;");
            Button btnShop = new Button("Browse Store");
            btnShop.getStyleClass().add("btn-primary");
            btnShop.setOnAction(e -> { showStorePage(); activate(btnStore); });
            page.getChildren().addAll(title, empty, btnShop);
        } else {
            VBox itemList = new VBox(10);

            for (var item : cartItems) {
                HBox row = new HBox(16);
                row.getStyleClass().add("card");
                row.setAlignment(Pos.CENTER_LEFT);

                Label name  = new Label(item.getProductName());
                name.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");
                HBox.setHgrow(name, Priority.ALWAYS);

                Label price = new Label(item.getFormattedUnitPrice());
                price.getStyleClass().add("price-label");

                Spinner<Integer> qty = new Spinner<>(1, 99, item.getQuantity());
                qty.setPrefWidth(80);
                qty.setStyle("-fx-background-color: #1a1a2e;");
                qty.valueProperty().addListener((obs, old, val) -> {
                    store.updateCartQuantity(item.getProductId(), val);
                    updateCartBadge();
                    showCartPage();
                });

                Label sub = new Label(item.getFormattedSubtotal());
                sub.setStyle("-fx-text-fill: #00d4aa; -fx-font-weight: bold;");

                Button btnRemove = new Button("✕");
                btnRemove.getStyleClass().addAll("btn-danger", "btn-small");
                btnRemove.setOnAction(e -> {
                    store.removeFromCart(item.getProductId());
                    updateCartBadge();
                    showCartPage();
                });

                row.getChildren().addAll(name, price, new Label("×"), qty, sub, btnRemove);
                itemList.getChildren().add(row);
            }

            // Total + checkout
            HBox footer = new HBox(20);
            footer.setAlignment(Pos.CENTER_RIGHT);
            footer.setPadding(new Insets(10, 0, 0, 0));

            Label total = new Label("Total:  " + String.format("R %.2f", store.getCartTotal()));
            total.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #00d4aa;");

            Button btnCheckout = new Button("Checkout →");
            btnCheckout.getStyleClass().add("btn-success");

            Button btnClear = new Button("Clear Cart");
            btnClear.getStyleClass().add("btn-danger");
            btnClear.setOnAction(e -> { store.clearCart(); updateCartBadge(); showCartPage(); });

            btnCheckout.setOnAction(e -> {
                var result = store.checkout(AuthService.getCurrentUser().getId());
                if (result.success()) {
                    updateCartBadge();
                    showAlert("Order Placed! 🎉", result.message(), Alert.AlertType.INFORMATION);
                    showOrdersPage();
                    activate(btnOrders);
                } else {
                    showAlert("Checkout Failed", result.message(), Alert.AlertType.ERROR);
                }
            });

            footer.getChildren().addAll(btnClear, total, btnCheckout);
            page.getChildren().addAll(title, itemList, footer);
        }

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        contentArea.getChildren().add(scroll);
    }

    // ── Orders page ────────────────────────────────────────────
    private void showOrdersPage() {
        contentArea.getChildren().clear();

        VBox page = new VBox(20);
        page.setPadding(new Insets(24));

        Label title = new Label("📦 My Orders");
        title.getStyleClass().add("section-title");

        var orders = store.getOrderHistory(AuthService.getCurrentUser().getId());

        if (orders.isEmpty()) {
            Label empty = new Label("You haven't placed any orders yet.");
            empty.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 14px;");
            page.getChildren().addAll(title, empty);
        } else {
            page.getChildren().add(title);
            for (var order : orders) {
                VBox orderCard = new VBox(10);
                orderCard.getStyleClass().add("card");

                HBox header = new HBox(16);
                header.setAlignment(Pos.CENTER_LEFT);

                Label orderId = new Label("Order #" + order.getId());
                orderId.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff; -fx-font-size: 14px;");

                Label status = new Label(order.getStatus());
                status.getStyleClass().add("COMPLETED".equals(order.getStatus()) ? "badge-green" : "badge-orange");

                Label date = new Label(order.getCreatedAt() != null ? order.getCreatedAt().substring(0, 10) : "");
                date.setStyle("-fx-text-fill: #555577; -fx-font-size: 11px;");

                Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

                Label total = new Label(order.getFormattedTotal());
                total.setStyle("-fx-text-fill: #00d4aa; -fx-font-weight: bold; -fx-font-size: 15px;");

                header.getChildren().addAll(orderId, status, date, sp, total);

                VBox items = new VBox(4);
                for (var item : order.getItems()) {
                    Label il = new Label("  • " + item.getProductName() +
                        "  ×" + item.getQuantity() + "  —  " + item.getFormattedSubtotal());
                    il.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 12px;");
                    items.getChildren().add(il);
                }

                orderCard.getChildren().addAll(header, new Separator(), items);
                page.getChildren().add(orderCard);
            }
        }

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        contentArea.getChildren().add(scroll);
    }

    // ── Profile page ───────────────────────────────────────────
    private void showProfilePage() {
        contentArea.getChildren().clear();
        var user = AuthService.getCurrentUser();

        VBox page = new VBox(20);
        page.setPadding(new Insets(24));
        page.setMaxWidth(500);

        Label title = new Label("👤 My Profile");
        title.getStyleClass().add("section-title");

        VBox card = new VBox(14);
        card.getStyleClass().add("card");

        for (String[] row : new String[][]{
                {"Full Name", user.getFullName()},
                {"Username",  user.getUsername()},
                {"Email",     user.getEmail()},
                {"Phone",     user.getPhone() != null ? user.getPhone() : "—"},
                {"Role",      user.getRole()},
                {"Member Since", user.getCreatedAt() != null ? user.getCreatedAt().substring(0, 10) : "—"}
        }) {
            HBox r = new HBox(16);
            Label k = new Label(row[0] + ":");
            k.setStyle("-fx-text-fill: #8888aa; -fx-min-width: 120;");
            Label v = new Label(row[1]);
            v.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");
            r.getChildren().addAll(k, v);
            card.getChildren().add(r);
        }

        Button btnLogout = new Button("Sign Out");
        btnLogout.getStyleClass().add("btn-danger");
        btnLogout.setOnAction(e -> { AuthService.logout(); MainApp.showLoginScreen(); });

        page.getChildren().addAll(title, card, btnLogout);
        contentArea.getChildren().add(page);
    }

    // ── Helpers ────────────────────────────────────────────────
    private ComboBox<String> combo(String prompt, String... items) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        cb.setValue(items[0]);
        cb.getStyleClass().add("combo-box");
        cb.setPromptText(prompt);
        return cb;
    }

    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.getDialogPane().setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: #e0e0e0;");
        alert.showAndWait();
    }
}
