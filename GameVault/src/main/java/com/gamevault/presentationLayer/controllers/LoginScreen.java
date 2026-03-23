package com.gamevault.presentationLayer.controllers;

import com.gamevault.logicLayer.AuthService;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

public class LoginScreen {

    private final AuthService auth = AuthService.getInstance();
    private BorderPane root;

    public Parent getRoot() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #0f0f1a;");

        // Left branding panel
        VBox leftPanel = buildBrandPanel();
        // Right form panel
        TabPane tabs = buildFormTabs();

        root.setLeft(leftPanel);
        root.setCenter(tabs);
        BorderPane.setAlignment(tabs, Pos.CENTER);
        return root;
    }

    private VBox buildBrandPanel() {
        VBox panel = new VBox(16);
        panel.setPrefWidth(400);
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #13132a; -fx-padding: 60;");

        Label logo = new Label("🎮");
        logo.setStyle("-fx-font-size: 60px;");

        Label name = new Label("GameVault");
        name.getStyleClass().add("title-label");
        name.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #6c63ff;");

        Label tagline = new Label("Your Ultimate\nGaming Destination");
        tagline.getStyleClass().add("subtitle-label");
        tagline.setTextAlignment(TextAlignment.CENTER);
        tagline.setAlignment(Pos.CENTER);
        tagline.setStyle("-fx-font-size: 16px; -fx-text-alignment: center;");

        Separator sep = new Separator();
        sep.setPrefWidth(200);

        VBox features = new VBox(12);
        features.setAlignment(Pos.CENTER_LEFT);
        for (String f : new String[]{
                "🕹  Games for every platform",
                "🎧  Top gaming peripherals",
                "🏆  Premium gaming chairs",
                "⚡  Fast & secure checkout"}) {
            Label lbl = new Label(f);
            lbl.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 13px;");
            features.getChildren().add(lbl);
        }

        panel.getChildren().addAll(logo, name, tagline, sep, features);
        return panel;
    }

    private TabPane buildFormTabs() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #0f0f1a; -fx-tab-min-width: 160px;");

        Tab loginTab = new Tab("  Sign In  ", buildLoginForm());
        Tab signupTab = new Tab("  Create Account  ", buildSignupForm());

        tabs.getTabs().addAll(loginTab, signupTab);
        return tabs;
    }

    // ── Login form ─────────────────────────────────────────────
    private VBox buildLoginForm() {
        VBox form = new VBox(16);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(50, 80, 50, 80));
        form.setStyle("-fx-background-color: #0f0f1a;");

        Label title = new Label("Welcome back");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label sub = new Label("Sign in to your GameVault account");
        sub.setStyle("-fx-text-fill: #8888aa;");

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Username");
        tfUsername.setMaxWidth(360);
        tfUsername.getStyleClass().add("text-field");

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Password");
        pfPassword.setMaxWidth(360);
        pfPassword.getStyleClass().add("password-field");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #ff5555; -fx-font-size: 12px;");
        errorLabel.setVisible(false);

        Button btnLogin = new Button("Sign In");
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setMaxWidth(360);
        btnLogin.setPrefWidth(360);

        Label hint = new Label("Demo: admin / admin123  or  mzingeli / pass123");
        hint.setStyle("-fx-text-fill: #555577; -fx-font-size: 11px;");

        btnLogin.setOnAction(e -> {
            var result = auth.login(tfUsername.getText(), pfPassword.getText());
            if (result.success()) {
                if (result.user().isAdmin()) MainApp.showAdminScreen();
                else MainApp.showStoreScreen();
            } else {
                errorLabel.setText(result.message());
                errorLabel.setVisible(true);
            }
        });

        pfPassword.setOnAction(e -> btnLogin.fire());

        form.getChildren().addAll(title, sub, new Separator(),
            makeFieldLabel("Username"), tfUsername,
            makeFieldLabel("Password"), pfPassword,
            errorLabel, btnLogin, hint);
        return form;
    }

    // ── Signup form ────────────────────────────────────────────
    private VBox buildSignupForm() {
        VBox form = new VBox(12);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(30, 80, 30, 80));
        form.setStyle("-fx-background-color: #0f0f1a;");

        Label title = new Label("Create Account");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label sub = new Label("Join GameVault and start gaming");
        sub.setStyle("-fx-text-fill: #8888aa;");

        TextField tfFullName = field("Full Name");
        TextField tfUsername = field("Username");
        TextField tfEmail    = field("Email Address");
        TextField tfPhone    = field("Phone (optional)");
        PasswordField pfPass  = pfield("Password (min 6 chars)");
        PasswordField pfConf  = pfield("Confirm Password");

        for (var f : new Control[]{tfFullName, tfUsername, tfEmail, tfPhone, pfPass, pfConf})
            ((Region) f).setMaxWidth(360);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #ff5555; -fx-font-size: 12px;");
        errorLabel.setVisible(false);

        Label successLabel = new Label();
        successLabel.setStyle("-fx-text-fill: #00d4aa; -fx-font-size: 12px;");
        successLabel.setVisible(false);

        Button btnRegister = new Button("Create Account");
        btnRegister.getStyleClass().add("btn-success");
        btnRegister.setMaxWidth(360);
        btnRegister.setPrefWidth(360);

        btnRegister.setOnAction(e -> {
            errorLabel.setVisible(false);
            successLabel.setVisible(false);
            var result = auth.register(
                tfUsername.getText(), tfEmail.getText(),
                pfPass.getText(), pfConf.getText(),
                tfFullName.getText(), tfPhone.getText());
            if (result.success()) {
                successLabel.setText(result.message());
                successLabel.setVisible(true);
                MainApp.showStoreScreen();
            } else {
                errorLabel.setText(result.message());
                errorLabel.setVisible(true);
            }
        });

        form.getChildren().addAll(title, sub, new Separator(),
            makeFieldLabel("Full Name"), tfFullName,
            makeFieldLabel("Username"), tfUsername,
            makeFieldLabel("Email"), tfEmail,
            makeFieldLabel("Phone"), tfPhone,
            makeFieldLabel("Password"), pfPass,
            makeFieldLabel("Confirm Password"), pfConf,
            errorLabel, successLabel, btnRegister);
        return form;
    }

    private Label makeFieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 11px;");
        VBox.setMargin(l, new Insets(4, 0, -6, 0));
        return l;
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("text-field");
        return tf;
    }

    private PasswordField pfield(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.getStyleClass().add("password-field");
        return pf;
    }
}
