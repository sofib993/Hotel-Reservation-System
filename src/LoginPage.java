import model.*;
import service.*;
import dao.*;


import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Hotel app with full-screen layout, side panel (Profile, Guest Management).
 */
public class LoginPage extends Application {

    private static final int SIDE_PANEL_WIDTH = 220;
    private static final String FIELD_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.08); " +
            "-fx-background-radius: 12; -fx-text-fill: #e8e8e8; -fx-prompt-text-fill: #606060; " +
            "-fx-border-color: rgba(255, 255, 255, 0.1); -fx-border-radius: 12; -fx-padding: 0 16 0 16;";
    private static final String DIALOG_FIELD = "-fx-background-color: #f5f5f5; -fx-background-radius: 8; " +
            "-fx-text-fill: #1a1a1a; -fx-prompt-text-fill: #666; -fx-font-size: 14px;";
    private static final String BTN_STYLE = "-fx-background-color: #e94560; -fx-background-radius: 12; " +
            "-fx-text-fill: white; -fx-cursor: hand;";
    private static final String BTN_HOVER = "-fx-background-color: #ff6b6b; -fx-background-radius: 12; " +
            "-fx-text-fill: white; -fx-cursor: hand;";
    private static final String SIDE_BTN = "-fx-background-color: transparent; -fx-text-fill: #c0c0c0; " +
            "-fx-font-size: 14px; -fx-alignment: center-left; -fx-cursor: hand; -fx-padding: 14 20;";
    private static final String SIDE_BTN_SEL = "-fx-background-color: rgba(233, 69, 96, 0.2); -fx-text-fill: #e94560; " +
            "-fx-font-size: 14px; -fx-alignment: center-left; -fx-cursor: hand; -fx-padding: 14 20;";

    private BorderPane mainLayout;
    private StackPane contentArea;
    private Button profileBtn, guestMgmtBtn, roomMgmtBtn;
    private VBox authView;

    // #region agent log helpers
    private static final String DEBUG_LOG_PATH = "C:\\Users\\sofon\\Downloads\\Hotel Reservation\\Hotel Reservation\\debug-9251f7.log";

    private static void appendDebugLog(String hypothesisId, String location, String message, String dataJson) {
        // Avoid logging secrets/PII; only log non-sensitive numeric/boolean fields from callers.
        try {
            long ts = System.currentTimeMillis();
            String line = String.format(
                    "{\"sessionId\":\"9251f7\",\"runId\":\"initial\",\"hypothesisId\":\"%s\",\"location\":\"%s\",\"message\":\"%s\",\"data\":%s,\"timestamp\":%d}%n",
                    hypothesisId, location, message, dataJson, ts
            );
            File logFile = new File(DEBUG_LOG_PATH);
            File parent = logFile.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (FileWriter fw = new FileWriter(logFile, true)) {
                fw.write(line);
            }
        } catch (IOException ignored) {
            // Intentionally ignore logging failures to avoid breaking the app.
            System.err.println("DEBUG LOG WRITE FAILED: " + ignored.getMessage());
        }
    }
    // #endregion agent log helpers

    private TextField styleField(TextField f) {
        f.setFont(Font.font("Segoe UI", 14));
        f.setPrefHeight(48);
        f.setStyle(FIELD_STYLE);
        f.setPrefWidth(320);
        return f;
    }

    private PasswordField stylePassword(PasswordField f) {
        f.setFont(Font.font("Segoe UI", 14));
        f.setPrefHeight(48);
        f.setStyle(FIELD_STYLE);
        f.setPrefWidth(320);
        return f;
    }

    private void styleDialogField(Control c) {
        c.setPrefWidth(280);
        c.setStyle(DIALOG_FIELD);
        if (c instanceof TextField) ((TextField) c).setFont(Font.font("Segoe UI", 14));
        if (c instanceof PasswordField) ((PasswordField) c).setFont(Font.font("Segoe UI", 14));
        if (c instanceof TextArea) ((TextArea) c).setFont(Font.font("Segoe UI", 14));
    }

    private void styleDialogLabel(Label l) {
        l.setStyle("-fx-text-fill: #1a1a1a;");
    }

    private void addDialogRow(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label lbl = new Label(labelText);
        styleDialogLabel(lbl);
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
    }

    private Button styleButton(Button b) {
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        b.setPrefHeight(48);
        b.setPrefWidth(320);
        b.setStyle(BTN_STYLE);
        b.setOnMouseEntered(e -> b.setStyle(BTN_HOVER));
        b.setOnMouseExited(e -> b.setStyle(BTN_STYLE));
        return b;
    }

    private void selectSideButton(Button selected) {
        profileBtn.setStyle(SIDE_BTN);
        guestMgmtBtn.setStyle(SIDE_BTN);
        roomMgmtBtn.setStyle(SIDE_BTN);
        selected.setStyle(SIDE_BTN_SEL);
    }

    private void switchToLoggedIn() {
        showMainWithSidePanel();
        selectSideButton(guestMgmtBtn);
        showGuestManagementSection();
        mainLayout.setCenter(contentArea);
    }

    private void showMainWithSidePanel() {
        mainLayout.setLeft(buildSidePanel());
    }

    private VBox buildSidePanel() {
        VBox side = new VBox(4);
        side.setPrefWidth(SIDE_PANEL_WIDTH);
        side.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3);");
        side.setPadding(new Insets(24, 0, 24, 0));

        Label title = new Label("Hotel");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#e8e8e8"));
        title.setPadding(new Insets(0, 0, 24, 20));
        side.getChildren().add(title);

        guestMgmtBtn = new Button("Guest Management");
        guestMgmtBtn.setMaxWidth(Double.MAX_VALUE);
        guestMgmtBtn.setStyle(SIDE_BTN_SEL);
        guestMgmtBtn.setOnAction(e -> {
            selectSideButton(guestMgmtBtn);
            showGuestManagementSection();
        });

        roomMgmtBtn = new Button("Room Management");
        roomMgmtBtn.setMaxWidth(Double.MAX_VALUE);
        roomMgmtBtn.setStyle(SIDE_BTN);
        roomMgmtBtn.setOnAction(e -> {
            selectSideButton(roomMgmtBtn);
            showRoomManagementSection();
        });

        profileBtn = new Button("Profile");
        profileBtn.setMaxWidth(Double.MAX_VALUE);
        profileBtn.setStyle(SIDE_BTN);
        profileBtn.setOnAction(e -> {
            selectSideButton(profileBtn);
            showProfileSection();
        });

        side.getChildren().addAll(guestMgmtBtn, roomMgmtBtn, profileBtn);

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        side.getChildren().add(spacer);

        Button logoutBtn = new Button("Log out");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle(SIDE_BTN);
        logoutBtn.setOnAction(e -> {
            AuthService.logout();
            mainLayout.setLeft(null);
            mainLayout.setCenter(authView);
        });
        side.getChildren().add(logoutBtn);

        return side;
    }

    private void showProfileSection() {
        int userId = AuthService.getCurrentUserId();
        UserProfile p = UserProfileService.getProfile(userId);
        contentArea.getChildren().clear();
        if (p == null) return;

        // Profile info panel
        VBox profileCard = new VBox(12);
        profileCard.setPadding(new Insets(24));
        profileCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.06); -fx-background-radius: 12;");
        Label profileHeading = new Label("Profile Info");
        profileHeading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        profileHeading.setTextFill(Color.web("#e8e8e8"));
        Label idLbl = new Label("ID: " + p.getId());
        Label userLbl = new Label("Username: " + p.getUsername());
        Label emailLbl = new Label("Email: " + p.getEmail());
        Label roleLbl = new Label("Role: " + p.getRole());
        Label createdLbl = new Label("Joined: " + p.getCreatedAt());
        for (Label l : new Label[]{idLbl, userLbl, emailLbl, roleLbl, createdLbl}) {
            l.setFont(Font.font("Segoe UI", 14));
            l.setTextFill(Color.web("#c0c0c0"));
        }
        profileCard.getChildren().addAll(profileHeading, idLbl, userLbl, emailLbl, roleLbl, createdLbl);

        // Change Password panel - always visible
        VBox changePassCard = new VBox(12);
        changePassCard.setPadding(new Insets(24));
        changePassCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.06); -fx-background-radius: 12;");
        Label changePassHeading = new Label("Change Password");
        changePassHeading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        changePassHeading.setTextFill(Color.web("#e8e8e8"));
        changePassCard.getChildren().add(changePassHeading);
        changePassCard.getChildren().add(buildChangePasswordContent());

        // Edit Profile panel - always visible
        VBox editProfileCard = new VBox(12);
        editProfileCard.setPadding(new Insets(24));
        editProfileCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.06); -fx-background-radius: 12;");
        Label editProfileHeading = new Label("Edit Profile");
        editProfileHeading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        editProfileHeading.setTextFill(Color.web("#e8e8e8"));
        editProfileCard.getChildren().add(editProfileHeading);
        editProfileCard.getChildren().add(buildEditProfileContent(p));

        VBox main = new VBox(16);
        main.setPadding(new Insets(24));
        main.getChildren().addAll(profileCard, changePassCard, editProfileCard);

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        contentArea.getChildren().add(scroll);
    }

    private VBox buildChangePasswordContent() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(20));

        PasswordField currentPass = new PasswordField();
        currentPass.setPromptText("Current password");
        stylePassword(currentPass);

        PasswordField newPass = new PasswordField();
        newPass.setPromptText("New password");
        stylePassword(newPass);

        PasswordField confirmPass = new PasswordField();
        confirmPass.setPromptText("Confirm new password");
        stylePassword(confirmPass);

        Label status = new Label();
        status.setFont(Font.font("Segoe UI", 12));
        status.setVisible(false);

        Button saveBtn = styleButton(new Button("CHANGE PASSWORD"));
        saveBtn.setOnAction(e -> {
            String cur = currentPass.getText();
            String np = newPass.getText();
            String conf = confirmPass.getText();
            if (cur.isEmpty() || np.isEmpty() || conf.isEmpty()) {
                status.setText("Fill in all fields");
                status.setTextFill(Color.web("#e94560"));
                status.setVisible(true);
                return;
            }
            if (!np.equals(conf)) {
                status.setText("New passwords do not match");
                status.setTextFill(Color.web("#e94560"));
                status.setVisible(true);
                return;
            }
            if (UserProfileService.changePassword(AuthService.getCurrentUserId(), cur, np)) {
                status.setText("Password changed successfully");
                status.setTextFill(Color.web("#4ade80"));
                status.setVisible(true);
                currentPass.clear();
                newPass.clear();
                confirmPass.clear();
            } else {
                status.setText("Current password is incorrect");
                status.setTextFill(Color.web("#e94560"));
                status.setVisible(true);
            }
        });

        box.getChildren().addAll(currentPass, newPass, confirmPass, status, saveBtn);
        return box;
    }

    private VBox buildEditProfileContent(UserProfile p) {
        VBox box = new VBox(16);
        box.setPadding(new Insets(20));

        TextField editUser = new TextField(p.getUsername());
        editUser.setPromptText("Username");
        styleField(editUser);

        TextField editEmail = new TextField(p.getEmail());
        editEmail.setPromptText("Email");
        styleField(editEmail);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("Admin", "Receptionist");
        roleCombo.setValue(p.getRole() != null && p.getRole().equals("Admin") ? "Admin" : "Receptionist");
        roleCombo.setPrefWidth(320);
        roleCombo.setPrefHeight(48);
        roleCombo.setStyle("-fx-background-color: rgba(255, 255, 255, 0.08); -fx-background-radius: 12; -fx-text-fill: #e8e8e8;");

        Label status = new Label();
        status.setFont(Font.font("Segoe UI", 12));
        status.setVisible(false);

        Button saveBtn = styleButton(new Button("SAVE CHANGES"));
        int userId = p.getId();
        saveBtn.setOnAction(e -> {
            String u = editUser.getText().trim();
            String em = editEmail.getText().trim();
            String role = roleCombo.getValue();
            if (u.isEmpty() || em.isEmpty()) {
                status.setText("Username and email required");
                status.setTextFill(Color.web("#e94560"));
                status.setVisible(true);
                return;
            }
            if (UserProfileService.updateProfile(userId, u, em, role)) {
                AuthService.updateCurrentUser(u, em, role);
                status.setText("Profile updated!");
                status.setTextFill(Color.web("#4ade80"));
                status.setVisible(true);
                showProfileSection();
            } else {
                status.setText("Username or email already taken");
                status.setTextFill(Color.web("#e94560"));
                status.setVisible(true);
            }
        });

        box.getChildren().addAll(editUser, editEmail, roleCombo, status, saveBtn);
        return box;
    }

    private void showGuestManagementSection() {
        contentArea.getChildren().clear();

        VBox main = new VBox(20);
        main.setPadding(new Insets(24));

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label heading = new Label("Guest Management");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        heading.setTextFill(Color.web("#e8e8e8"));

        Button addBtn = new Button("+ Add Guest");
        addBtn.setStyle(BTN_STYLE);
        addBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        addBtn.setOnMouseEntered(e -> addBtn.setStyle(BTN_HOVER));
        addBtn.setOnMouseExited(e -> addBtn.setStyle(BTN_STYLE));
        addBtn.setOnAction(e -> showAddGuestDialog());

        topBar.getChildren().addAll(heading, addBtn);

        // Table of guests
        TableView<Guest> table = new TableView<>();
        table.setPlaceholder(new Label("No guests yet. Click 'Add Guest' to register."));
        table.setStyle("-fx-background-color: rgba(255, 255, 255, 0.04);");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Guest, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Guest, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFullName()));
        TableColumn<Guest, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<Guest, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Guest, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Guest, String> checkInCol = new TableColumn<>("Check-in");
        checkInCol.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        TableColumn<Guest, String> checkOutCol = new TableColumn<>("Check-out");
        checkOutCol.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        TableColumn<Guest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(phoneCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(roomCol);
        table.getColumns().add(checkInCol);
        table.getColumns().add(checkOutCol);
        table.getColumns().add(statusCol);

        ObservableList<Guest> guestList = FXCollections.observableArrayList(GuestService.listAllGuests());
        table.setItems(guestList);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: #e8e8e8; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> {
            guestList.setAll(GuestService.listAllGuests());
        });
        topBar.getChildren().add(refreshBtn);

        // Context menu for Edit / Delete
        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> {
            Guest selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showEditGuestDialog(selected);
        });
        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(e -> {
            Guest selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (new Alert(Alert.AlertType.CONFIRMATION, "Delete guest " + selected.getFullName() + "?").showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                    GuestService.deleteGuest(selected.getId());
                    guestList.setAll(GuestService.listAllGuests());
                }
            }
        });
        contextMenu.getItems().addAll(editItem, deleteItem);
        table.setContextMenu(contextMenu);

        table.setPrefHeight(400);
        main.getChildren().addAll(topBar, table);

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        contentArea.getChildren().add(scroll);
    }

    private void showRoomManagementSection() {
        contentArea.getChildren().clear();

        VBox main = new VBox(20);
        main.setPadding(new Insets(24));

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label heading = new Label("Room Management");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        heading.setTextFill(Color.web("#e8e8e8"));

        Button addBtn = new Button("+ Add Room");
        addBtn.setStyle(BTN_STYLE);
        addBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        addBtn.setOnMouseEntered(e -> addBtn.setStyle(BTN_HOVER));
        addBtn.setOnMouseExited(e -> addBtn.setStyle(BTN_STYLE));
        addBtn.setOnAction(e -> showAddRoomDialog());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: #e8e8e8; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> showRoomManagementSection());

        topBar.getChildren().addAll(heading, addBtn, refreshBtn);

        TableView<Room> table = new TableView<>();
        table.setPlaceholder(new Label("No rooms yet. Add rooms in Room Management first, then assign them to guests."));
        table.setStyle("-fx-background-color: rgba(255, 255, 255, 0.04);");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Room, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Room, String> roomNumCol = new TableColumn<>("Room #");
        roomNumCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Room, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        TableColumn<Room, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<Room, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(new PropertyValueFactory<>("currentGuestName"));

        table.getColumns().add(idCol);
        table.getColumns().add(roomNumCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(guestCol);

        ObservableList<Room> roomList = FXCollections.observableArrayList(RoomService.listAllRooms());
        table.setItems(roomList);

        ContextMenu contextMenu = new ContextMenu();
        MenuItem deleteItem = new MenuItem("Delete Room");
        deleteItem.setOnAction(e -> {
            Room selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (!"Available".equals(selected.getStatus())) {
                    new Alert(Alert.AlertType.WARNING, "Cannot delete room with guest. Check out the guest first.").show();
                    return;
                }
                if (new Alert(Alert.AlertType.CONFIRMATION, "Delete room " + selected.getRoomNumber() + "?").showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                    RoomService.deleteRoom(selected.getId());
                    showRoomManagementSection();
                }
            }
        });
        contextMenu.getItems().add(deleteItem);
        table.setContextMenu(contextMenu);

        table.setPrefHeight(400);
        main.getChildren().addAll(topBar, table);

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        contentArea.getChildren().add(scroll);
    }

    private void applyDialogStyles(Dialog<?> dialog) {
        try {
            dialog.getDialogPane().getStylesheets().add(getClass().getResource("hotel.css").toExternalForm());
        } catch (Exception ignored) { }
    }

    private void showAddRoomDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Add Room");
        dialog.setHeaderText("Add a new room");
        applyDialogStyles(dialog);

        ButtonType addType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField roomNumber = new TextField();
        roomNumber.setPromptText("Room number (e.g. 101)");
        styleDialogField(roomNumber);

        ComboBox<String> roomType = new ComboBox<>(FXCollections.observableArrayList("Single", "Double", "Suite", "Deluxe", "Standard"));
        roomType.setValue("Standard");
        roomType.setPrefWidth(280);
        roomType.setPrefHeight(48);
        roomType.setStyle(DIALOG_FIELD);

        Label lblNum = new Label("Room number*:");
        Label lblType = new Label("Room type:");
        styleDialogLabel(lblNum);
        styleDialogLabel(lblType);

        grid.add(lblNum, 0, 0);
        grid.add(roomNumber, 1, 0);
        grid.add(lblType, 0, 1);
        grid.add(roomType, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addType);
        addButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String err = Room.validateRoomNumber(roomNumber.getText());
            if (err != null) {
                new Alert(Alert.AlertType.WARNING, err).showAndWait();
                ev.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == addType ? roomNumber.getText().trim() : null);

        dialog.showAndWait().ifPresent(num -> {
            if (RoomService.addRoom(num, roomType.getValue()) != -1) {
                showRoomManagementSection();
            } else {
                new Alert(Alert.AlertType.ERROR, "Room number may already exist.").show();
            }
        });
    }

    private void showAddGuestDialog() {
        Dialog<Guest> dialog = new Dialog<>();
        dialog.setTitle("Add Guest");
        dialog.setHeaderText("Register a new guest");
        applyDialogStyles(dialog);

        ButtonType addType = new ButtonType("Add Guest", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField firstName = new TextField();
        firstName.setPromptText("First name");
        TextField lastName = new TextField();
        lastName.setPromptText("Last name");
        TextField phone = new TextField();
        phone.setPromptText("Phone (digits, +, spaces, dashes)");
        TextField email = new TextField();
        email.setPromptText("Email");
        TextField idNumber = new TextField();
        idNumber.setPromptText("ID / Passport number");
        TextField nationality = new TextField();
        nationality.setPromptText("Nationality");
        TextField address = new TextField();
        address.setPromptText("Address");
        TextField checkIn = new TextField();
        checkIn.setPromptText("Check-in (YYYY-MM-DD)");
        TextField checkOut = new TextField();
        checkOut.setPromptText("Check-out (YYYY-MM-DD)");
        ComboBox<String> roomCombo = new ComboBox<>();
        roomCombo.setPromptText("Select room (optional)");
        roomCombo.getItems().add("");
        for (Room r : RoomService.listAllRooms()) {
            if ("Available".equals(r.getStatus())) {
                roomCombo.getItems().add(r.getRoomNumber() + " - " + r.getRoomType());
            }
        }
        for (TextField t : new TextField[]{firstName, lastName, phone, email, idNumber, nationality, address, checkIn, checkOut}) {
            styleDialogField(t);
        }
        roomCombo.setPrefWidth(280);
        roomCombo.setPrefHeight(48);
        roomCombo.setStyle(DIALOG_FIELD);
        Spinner<Integer> numGuests = new Spinner<>(1, 20, 1);
        TextArea specialRequests = new TextArea();
        specialRequests.setPromptText("Special requests");
        specialRequests.setPrefRowCount(2);
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Booked", "Checked-in", "Checked-out", "Cancelled"));
        status.setValue("Booked");
        ComboBox<String> paymentStatus = new ComboBox<>(FXCollections.observableArrayList("Pending", "Paid", "Refunded"));
        paymentStatus.setValue("Pending");

        styleDialogField(numGuests);
        styleDialogField(specialRequests);
        status.setPrefWidth(280);
        paymentStatus.setPrefWidth(280);
        status.setStyle(DIALOG_FIELD);
        paymentStatus.setStyle(DIALOG_FIELD);

        int row = 0;
        addDialogRow(grid, row++, "First name*:", firstName);
        addDialogRow(grid, row++, "Last name*:", lastName);
        addDialogRow(grid, row++, "Phone:", phone);
        addDialogRow(grid, row++, "Email:", email);
        addDialogRow(grid, row++, "ID/Passport:", idNumber);
        addDialogRow(grid, row++, "Nationality:", nationality);
        addDialogRow(grid, row++, "Address:", address);
        addDialogRow(grid, row++, "Check-in (YYYY-MM-DD):", checkIn);
        addDialogRow(grid, row++, "Check-out (YYYY-MM-DD):", checkOut);
        addDialogRow(grid, row++, "Room:", roomCombo);
        addDialogRow(grid, row++, "No. guests:", numGuests);
        addDialogRow(grid, row++, "Special requests:", specialRequests);
        addDialogRow(grid, row++, "Status:", status);
        addDialogRow(grid, row++, "Payment:", paymentStatus);

        dialog.getDialogPane().setContent(grid);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addType);
        addButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String err = Guest.validate(firstName.getText(), lastName.getText(), phone.getText(),
                    email.getText(), checkIn.getText(), checkOut.getText());
            if (err != null) {
                new Alert(Alert.AlertType.WARNING, err).showAndWait();
                ev.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn != addType) return null;
            String roomSel = roomCombo.getValue();
            String roomNum = (roomSel == null || roomSel.isEmpty()) ? "" : roomSel.split(" - ")[0].trim();
            return new Guest(-1, firstName.getText().trim(), lastName.getText().trim(),
                    phone.getText(), email.getText(), idNumber.getText(), nationality.getText(), address.getText(),
                    checkIn.getText(), checkOut.getText(), roomNum, "",
                    numGuests.getValue(), specialRequests.getText(), status.getValue(), paymentStatus.getValue(), null, "", "");
        });

        dialog.showAndWait().ifPresent(g -> {
            int id = GuestService.addGuest(g.getFirstName(), g.getLastName(), g.getPhone(), g.getEmail(),
                    g.getIdNumber(), g.getNationality(), g.getAddress(), g.getCheckIn(), g.getCheckOut(),
                    g.getRoomNumber(), g.getNumGuests(), g.getSpecialRequests(),
                    g.getStatus(), g.getPaymentStatus());
            if (id != -1) {
                showGuestManagementSection();
            }
        });
    }

    private void showEditGuestDialog(Guest g) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Edit Guest");
        dialog.setHeaderText("Edit guest: " + g.getFullName());
        applyDialogStyles(dialog);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField firstName = new TextField(g.getFirstName());
        TextField lastName = new TextField(g.getLastName());
        TextField phone = new TextField(g.getPhone());
        TextField email = new TextField(g.getEmail());
        TextField idNumber = new TextField(g.getIdNumber());
        TextField nationality = new TextField(g.getNationality());
        TextField address = new TextField(g.getAddress());
        TextField checkIn = new TextField(g.getCheckIn());
        TextField checkOut = new TextField(g.getCheckOut());
        ComboBox<String> roomCombo = new ComboBox<>();
        roomCombo.setPromptText("Select room (optional)");
        roomCombo.getItems().add("");
        for (Room r : RoomService.listAllRooms()) {
            String opt = r.getRoomNumber() + " - " + r.getRoomType();
            roomCombo.getItems().add(opt);
            if (r.getRoomNumber().equals(g.getRoomNumber())) roomCombo.setValue(opt);
        }
        if (roomCombo.getValue() == null && !g.getRoomNumber().isEmpty()) {
            roomCombo.getItems().add(g.getRoomNumber());
            roomCombo.setValue(g.getRoomNumber());
        }
        for (TextField t : new TextField[]{firstName, lastName, phone, email, idNumber, nationality, address, checkIn, checkOut}) {
            styleDialogField(t);
        }
        roomCombo.setPrefWidth(280);
        roomCombo.setPrefHeight(48);
        roomCombo.setStyle(DIALOG_FIELD);
        Spinner<Integer> numGuests = new Spinner<>(1, 20, g.getNumGuests());
        styleDialogField(numGuests);
        TextArea specialRequests = new TextArea(g.getSpecialRequests());
        specialRequests.setPrefRowCount(2);
        styleDialogField(specialRequests);
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Booked", "Checked-in", "Checked-out", "Cancelled"));
        status.setValue(g.getStatus().isEmpty() || g.getStatus().equals("Reserved") ? "Booked" : g.getStatus());
        ComboBox<String> paymentStatus = new ComboBox<>(FXCollections.observableArrayList("Pending", "Paid", "Refunded"));
        paymentStatus.setValue(g.getPaymentStatus());
        status.setPrefWidth(280);
        paymentStatus.setPrefWidth(280);
        status.setStyle(DIALOG_FIELD);
        paymentStatus.setStyle(DIALOG_FIELD);

        int row = 0;
        addDialogRow(grid, row++, "First name*:", firstName);
        addDialogRow(grid, row++, "Last name*:", lastName);
        addDialogRow(grid, row++, "Phone:", phone);
        addDialogRow(grid, row++, "Email:", email);
        addDialogRow(grid, row++, "ID/Passport:", idNumber);
        addDialogRow(grid, row++, "Nationality:", nationality);
        addDialogRow(grid, row++, "Address:", address);
        addDialogRow(grid, row++, "Check-in (YYYY-MM-DD):", checkIn);
        addDialogRow(grid, row++, "Check-out (YYYY-MM-DD):", checkOut);
        addDialogRow(grid, row++, "Room:", roomCombo);
        addDialogRow(grid, row++, "No. guests:", numGuests);
        addDialogRow(grid, row++, "Special requests:", specialRequests);
        addDialogRow(grid, row++, "Status:", status);
        addDialogRow(grid, row++, "Payment:", paymentStatus);

        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String err = Guest.validate(firstName.getText(), lastName.getText(), phone.getText(),
                    email.getText(), checkIn.getText(), checkOut.getText());
            if (err != null) {
                new Alert(Alert.AlertType.WARNING, err).showAndWait();
                ev.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == saveType);

        dialog.showAndWait().ifPresent(save -> {
            String roomSel = roomCombo.getValue();
            String roomNum = (roomSel == null || roomSel.isEmpty()) ? "" : roomSel.split(" - ")[0].trim();
            if (GuestService.updateGuest(g.getId(), firstName.getText().trim(), lastName.getText().trim(),
                    phone.getText(), email.getText(), idNumber.getText(), nationality.getText(), address.getText(),
                    checkIn.getText(), checkOut.getText(), roomNum,
                    numGuests.getValue(), specialRequests.getText(), status.getValue(), paymentStatus.getValue())) {
                showGuestManagementSection();
            }
        });
    }

    @Override
    public void start(Stage primaryStage) {
        // #region agent log
        appendDebugLog(
                "H0_appStart",
                "LoginPage.java:start",
                "JavaFX app start invoked",
                "{}"
        );
        // #endregion agent log

        primaryStage.setTitle("Hotel Management");
        primaryStage.setMaximized(true);
        primaryStage.setResizable(true);

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #0f0f14;");

        Rectangle bg = new Rectangle(1920, 1080);
        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1a1a2e")),
                new Stop(0.5, Color.web("#16213e")),
                new Stop(1, Color.web("#0f3460"))
        );
        bg.setFill(gradient);
        bg.widthProperty().bind(root.widthProperty());
        bg.heightProperty().bind(root.heightProperty());

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: transparent;");

        root.getChildren().addAll(bg, mainLayout);

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(24));

        // ========== AUTH VIEW (login / register) ==========
        authView = buildAuthView();
        mainLayout.setCenter(authView);

        Scene scene = new Scene(root, 1200, 800);
        try {
            scene.getStylesheets().add(getClass().getResource("hotel.css").toExternalForm());
        } catch (Exception ignored) { }
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox buildAuthView() {
        StackPane authRoot = new StackPane();
        authRoot.setStyle("-fx-background-color: transparent;");

        VBox authContainer = new VBox(24);
        authContainer.setAlignment(Pos.CENTER);
        authContainer.setPadding(new Insets(48));

        // Login card
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        styleField(usernameField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        stylePassword(passwordField);

        Label loginStatus = new Label();
        loginStatus.setFont(Font.font("Segoe UI", 12));
        loginStatus.setTextFill(Color.web("#e94560"));
        loginStatus.setVisible(false);

        Button loginBtn = styleButton(new Button("SIGN IN"));
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            // #region agent log
            appendDebugLog(
                    "H1_inputValidation",
                    "LoginPage.java:loginBtn",
                    "Login action invoked",
                    String.format("{\"usernameLen\":%d,\"passwordLen\":%d,\"usernameEmpty\":%b,\"passwordEmpty\":%b}",
                            username.length(),
                            password == null ? 0 : password.length(),
                            username.isEmpty(),
                            password == null || password.isEmpty())
            );
            // #endregion agent log

            if (username.isEmpty() || password.isEmpty()) {
                loginStatus.setText("Please enter username and password");
                loginStatus.setTextFill(Color.web("#e94560"));
                loginStatus.setVisible(true);
                return;
            }

            try {
                // #region agent log
                appendDebugLog(
                        "H2_loginReturn",
                        "LoginPage.java:loginBtn",
                        "Calling AuthService.login",
                        String.format("{\"usernameLen\":%d}", username.length())
                );
                // #endregion agent log

                int userId = AuthService.login(username, password);

                // #region agent log
                appendDebugLog(
                        "H2_loginReturn",
                        "LoginPage.java:loginBtn",
                        "AuthService.login returned",
                        String.format("{\"returnedUserId\":%d,\"loginBranchSuccess\":%b}", userId, userId != -1)
                );
                // #endregion agent log

                if (userId != -1) {
                    // #region agent log
                    appendDebugLog(
                            "H4_switchToLoggedIn",
                            "LoginPage.java:loginBtn",
                            "switchToLoggedIn() starting",
                            "{}"
                    );
                    // #endregion agent log
                    switchToLoggedIn();
                    // #region agent log
                    appendDebugLog(
                            "H4_switchToLoggedIn",
                            "LoginPage.java:loginBtn",
                            "switchToLoggedIn() completed",
                            "{}"
                    );
                    // #endregion agent log
                } else {
                    loginStatus.setText("Invalid username or password");
                    loginStatus.setTextFill(Color.web("#e94560"));
                    loginStatus.setVisible(true);
                }
            } catch (Exception ex) {
                // #region agent log
                String exType = ex.getClass().getName();
                String exMsg = ex.getMessage();
                if (exMsg == null) exMsg = "";
                appendDebugLog(
                        "H3_exceptions",
                        "LoginPage.java:loginBtn",
                        "Exception during login flow",
                        String.format("{\"exceptionType\":\"%s\",\"exceptionMsg\":\"%s\"}",
                                exType.replace("\"", "'"),
                                exMsg.replace("\"", "'"))
                );
                // #endregion agent log
                throw ex; // Preserve current runtime behavior (previously this would crash).
            }
        });

        Label loginTitle = new Label("Welcome Back");
        loginTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        loginTitle.setTextFill(Color.web("#e8e8e8"));
        Label loginSub = new Label("Sign in to continue");
        loginSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        loginSub.setTextFill(Color.web("#a0a0a0"));

        Hyperlink toRegister = new Hyperlink("Create an account");
        toRegister.setFont(Font.font("Segoe UI", 12));
        toRegister.setTextFill(Color.web("#e94560"));
        toRegister.setStyle("-fx-underline: false; -fx-cursor: hand;");

        VBox loginCard = buildCard(loginTitle, loginSub,
                usernameField, passwordField, loginStatus, loginBtn, toRegister);

        // Register card
        TextField regUserField = new TextField();
        regUserField.setPromptText("Username");
        styleField(regUserField);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        styleField(emailField);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("Admin", "Receptionist");
        roleCombo.setValue("Receptionist");
        roleCombo.setPrefWidth(320);
        roleCombo.setPrefHeight(48);
        roleCombo.setStyle("-fx-background-color: rgba(255, 255, 255, 0.08); -fx-background-radius: 12; -fx-text-fill: #e8e8e8;");

        PasswordField regPassField = new PasswordField();
        regPassField.setPromptText("Password");
        stylePassword(regPassField);

        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirm Password");
        stylePassword(confirmPassField);

        Label regStatus = new Label();
        regStatus.setFont(Font.font("Segoe UI", 12));
        regStatus.setTextFill(Color.web("#e94560"));
        regStatus.setVisible(false);

        Button registerBtn = styleButton(new Button("CREATE ACCOUNT"));
        registerBtn.setOnAction(e -> {
            String username = regUserField.getText().trim();
            String email = emailField.getText().trim();
            String password = regPassField.getText();
            String confirm = confirmPassField.getText();
            String role = roleCombo.getValue();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                regStatus.setText("Please fill in all fields");
                regStatus.setTextFill(Color.web("#e94560"));
                regStatus.setVisible(true);
                return;
            }
            if (!password.equals(confirm)) {
                regStatus.setText("Passwords do not match");
                regStatus.setTextFill(Color.web("#e94560"));
                regStatus.setVisible(true);
                return;
            }
            if (AuthService.register(username, email, password, role) != -1) {
                switchToLoggedIn();
            } else {
                regStatus.setText("Username or email already exists");
                regStatus.setTextFill(Color.web("#e94560"));
                regStatus.setVisible(true);
            }
        });

        Label regTitle = new Label("Create Account");
        regTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        regTitle.setTextFill(Color.web("#e8e8e8"));
        Label regSub = new Label("Join us today");
        regSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        regSub.setTextFill(Color.web("#a0a0a0"));

        Hyperlink toLogin = new Hyperlink("Already have an account? Sign in");
        toLogin.setFont(Font.font("Segoe UI", 12));
        toLogin.setTextFill(Color.web("#e94560"));
        toLogin.setStyle("-fx-underline: false; -fx-cursor: hand;");

        VBox registerCard = buildCard(regTitle, regSub,
                regUserField, emailField, roleCombo, regPassField, confirmPassField, regStatus, registerBtn, toLogin);

        StackPane cardsStack = new StackPane();
        cardsStack.getChildren().addAll(registerCard, loginCard);
        registerCard.setVisible(false);

        toRegister.setOnAction(e -> {
            loginCard.setVisible(false);
            registerCard.setVisible(true);
            loginStatus.setVisible(false);
        });
        toLogin.setOnAction(e -> {
            registerCard.setVisible(false);
            loginCard.setVisible(true);
            regStatus.setVisible(false);
        });

        authContainer.getChildren().add(cardsStack);
        authRoot.getChildren().add(authContainer);

        return new VBox(authRoot);
    }

    private VBox buildCard(Label title, Label subtitle, javafx.scene.Node... content) {
        StackPane card = new StackPane();
        card.setStyle("-fx-background-color: rgba(255, 255, 255, 0.06); " +
                "-fx-background-radius: 20; -fx-border-color: rgba(255, 255, 255, 0.12); " +
                "-fx-border-radius: 20; -fx-border-width: 1;");
        card.setPadding(new Insets(40));
        card.setEffect(new DropShadow(30, 0, 10, Color.web("#e94560", 0.3)));

        VBox inner = new VBox(12);
        inner.setAlignment(Pos.CENTER);
        inner.getChildren().add(title);
        if (subtitle.getText() != null && !subtitle.getText().isEmpty()) {
            inner.getChildren().add(subtitle);
        }
        inner.getChildren().add(new Region() { { setPrefHeight(4); } });
        for (javafx.scene.Node n : content) inner.getChildren().add(n);
        card.getChildren().add(inner);
        return new VBox(card);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
