package mis.javafxhsrfare;

import java.util.Locale;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

public class AppHsrFare extends Application {

    // 票價計算物件
    private final HsrFare fare = new HsrFare();

    private ComboBox<String> cboFrom;
    private ComboBox<String> cboTo;
    private TextField txtQuantity;
    private CheckBox chkChild;

    private Label lblDirection;
    private Label lblDepart;
    private Label lblArrive;
    private Label lblType;
    private Label lblSingle;
    private Label lblAmount;
    private Label lblTotal;
    private Label lblError;

    private final Circle[] dots = new Circle[4];
    private final Line[] segments = new Line[3];
    private final Label[] stationLabels = new Label[4];

    @Override
    public void start(Stage stage) {
        // 1. 使用 GridPane 建立主版面
        GridPane root = new GridPane();
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(18, 22, 14, 22));
        root.setVgap(12);
        root.setPrefWidth(540);

        ColumnConstraints mainColumn = new ColumnConstraints();
        mainColumn.setHgrow(Priority.ALWAYS);
        mainColumn.setFillWidth(true);
        root.getColumnConstraints().add(mainColumn);

        // 2. 標題
        VBox title = new VBox(3,
                label("Rail Journey", "title"),
                label("高鐵旅程票價查詢", "subtitle"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label icon = label("RAIL", "rail-icon");
        icon.setAlignment(Pos.CENTER);
        HBox header = new HBox(15, title, spacer, icon);
        header.setAlignment(Pos.CENTER_LEFT);
        root.add(header, 0, 0);

        // 3. 路線圖
        VBox routeCard = new VBox(9,
                label("行駛區間", "section-label"), createRoute());
        routeCard.getStyleClass().add("route-card");
        root.add(routeCard, 0, 1);

        // 4. 起點、終點和交換按鈕
        cboFrom = new ComboBox<>();
        cboTo = new ComboBox<>();
        cboFrom.getItems().addAll(fare.getStations());
        cboTo.getItems().addAll(fare.getStations());
        cboFrom.setValue("台北");
        cboTo.setValue("台中");
        cboFrom.setMaxWidth(Double.MAX_VALUE);
        cboTo.setMaxWidth(Double.MAX_VALUE);

        Button btnSwap = new Button("⇄");
        btnSwap.getStyleClass().add("swap-button");
        btnSwap.setAccessibleText("交換起點站與終點站");
        btnSwap.setOnAction(e -> swapStations());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(7);

        ColumnConstraints left = new ColumnConstraints();
        left.setHgrow(Priority.ALWAYS);
        left.setPercentWidth(45);
        ColumnConstraints middle = new ColumnConstraints();
        middle.setPercentWidth(10);
        ColumnConstraints right = new ColumnConstraints();
        right.setHgrow(Priority.ALWAYS);
        right.setPercentWidth(45);
        form.getColumnConstraints().addAll(left, middle, right);

        form.add(label("起點站", "field-label"), 0, 0);
        form.add(label("終點站", "field-label"), 2, 0);
        form.add(cboFrom, 0, 1);
        form.add(btnSwap, 1, 1);
        form.add(cboTo, 2, 1);
        btnSwap.setMaxWidth(Double.MAX_VALUE);
        root.add(form, 0, 2);

        // 5. 張數與 CheckBox
        txtQuantity = new TextField("1");
        txtQuantity.setPromptText("請輸入張數");

        chkChild = new CheckBox("孩童票（半價）");
        chkChild.getStyleClass().add("ticket-checkbox");
        chkChild.setMaxWidth(Double.MAX_VALUE);

        GridPane options = new GridPane();
        options.setHgap(12);
        options.setVgap(7);

        ColumnConstraints opt1 = new ColumnConstraints();
        opt1.setPercentWidth(50);
        ColumnConstraints opt2 = new ColumnConstraints();
        opt2.setPercentWidth(50);
        options.getColumnConstraints().addAll(opt1, opt2);
        options.add(label("購票張數", "field-label"), 0, 0);
        options.add(label("票種選擇", "field-label"), 1, 0);
        options.add(txtQuantity, 0, 1);
        options.add(chkChild, 1, 1);
        root.add(options, 0, 3);

        // 6. 查詢按鈕與錯誤訊息
        Button btnQuery = new Button("查詢票價  →");
        btnQuery.getStyleClass().add("query-button");
        btnQuery.setMaxWidth(Double.MAX_VALUE);
        btnQuery.setOnAction(e -> queryFare());
        root.add(btnQuery, 0, 4);

        lblError = label("", "error-message");
        lblError.setWrapText(true);
        lblError.setMinHeight(Region.USE_PREF_SIZE);
        lblError.setMaxWidth(Double.MAX_VALUE);
        lblError.setVisible(false);
        lblError.setManaged(false);

        // 7. 電子車票結果
        VBox resultArea = new VBox(9, lblError, createTicket());
        root.add(resultArea, 0, 5);

        Label note = label("票價依課堂指定資料計算，非即時訂票資訊。", "note");
        note.setMaxWidth(Double.MAX_VALUE);
        note.setAlignment(Pos.CENTER);
        root.add(note, 0, 6);

        // 8. 輸入變更時清除舊的查詢結果
        cboFrom.setOnAction(e -> clearResult());
        cboTo.setOnAction(e -> clearResult());
        chkChild.setOnAction(e -> clearResult());
        txtQuantity.textProperty().addListener((obs, oldValue, newValue) -> clearResult());
        txtQuantity.setOnAction(e -> queryFare());

        // 初始顯示台北到台中，全票一張
        queryFare();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Rail Journey | 高鐵票價查詢");
        stage.setScene(scene);
        stage.setMinWidth(500);
        stage.show();
        stage.setMinHeight(stage.getHeight() + 35);
        stage.setHeight(stage.getMinHeight());
    }

    // 建立車站路線圖，依畫面寬度自動排列
    private Pane createRoute() {
        Pane pane = new Pane();
        pane.setPrefHeight(54);
        pane.setMinHeight(54);
        pane.setMaxWidth(Double.MAX_VALUE);

        // 車站位置：12.5%、37.5%、62.5%、87.5%。
        for (int i = 0; i < segments.length; i++) {
            Line line = new Line();
            line.getStyleClass().add("route-segment");
            line.startXProperty().bind(pane.widthProperty().multiply((i + 0.5) / 4));
            line.endXProperty().bind(pane.widthProperty().multiply((i + 1.5) / 4));
            line.setStartY(11);
            line.setEndY(11);
            segments[i] = line;
            pane.getChildren().add(line);
        }

        String[] stations = fare.getStations();
        for (int i = 0; i < dots.length; i++) {
            Circle dot = new Circle(8);
            dot.getStyleClass().add("station-dot");
            dot.centerXProperty().bind(pane.widthProperty().multiply((i + 0.5) / 4));
            dot.setCenterY(11);
            dots[i] = dot;

            Label name = label(stations[i], "station-name");
            name.setAlignment(Pos.CENTER);
            name.setMinWidth(80);
            name.setPrefWidth(80);
            name.setMaxWidth(80);
            name.layoutXProperty().bind(
                    pane.widthProperty().multiply((i + 0.5) / 4).subtract(40));
            name.setLayoutY(27);
            stationLabels[i] = name;
            pane.getChildren().addAll(dot, name);
        }
        return pane;
    }

    private void updateRoute() {
        int from = cboFrom.getSelectionModel().getSelectedIndex();
        int to = cboTo.getSelectionModel().getSelectedIndex();
        int low = Math.min(from, to);
        int high = Math.max(from, to);

        for (int i = 0; i < dots.length; i++) {
            setActive(dots[i], i >= low && i <= high);
            setActive(stationLabels[i], i >= low && i <= high);
        }
        for (int i = 0; i < segments.length; i++) {
            setActive(segments[i], i >= low && i < high);
        }
    }

    private void setActive(javafx.scene.Node node, boolean active) {
        node.getStyleClass().remove("active");
        if (active) {
            node.getStyleClass().add("active");
        }
    }

    // 建立查詢結果卡片
    private VBox createTicket() {
        lblDirection = label("南下", "ticket-heading");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox ticketHeader = new HBox(
                label("票價查詢結果", "ticket-heading"), spacer, lblDirection);
        ticketHeader.getStyleClass().add("ticket-header");

        lblDepart = label("台北", "journey-station");
        lblArrive = label("台中", "journey-station");
        HBox journey = new HBox(20,
                lblDepart, label("⟶", "journey-arrow"), lblArrive);
        journey.setAlignment(Pos.CENTER);

        lblType = label("全票", "detail-value");
        lblSingle = label("NT$ 700", "detail-value");
        lblAmount = label("1 張", "detail-value");

        GridPane details = new GridPane();
        details.setHgap(10);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / 3);
            details.getColumnConstraints().add(col);
        }
        lblAmount.setWrapText(true);
        lblAmount.setMinHeight(Region.USE_PREF_SIZE);
        details.add(detail("票種", lblType), 0, 0);
        details.add(detail("單張票價", lblSingle), 1, 0);
        details.add(detail("購票張數", lblAmount), 2, 0);

        lblTotal = label("700", "total-price");
        Region totalSpacer = new Region();
        HBox.setHgrow(totalSpacer, Priority.ALWAYS);
        HBox total = new HBox(7, label("總計金額", "total-label"),
                totalSpacer, label("NT$", "currency"), lblTotal);
        total.setAlignment(Pos.CENTER_LEFT);
        total.getStyleClass().add("total-row");

        VBox body = new VBox(16, journey, details, total);
        body.getStyleClass().add("ticket-body");

        VBox ticket = new VBox(ticketHeader, body);
        ticket.getStyleClass().add("ticket-card");
        return ticket;
    }

    private VBox detail(String caption, Label value) {
        return new VBox(5, label(caption, "detail-label"), value);
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    // 查詢事件：讀取輸入、呼叫 HsrFare、顯示結果
    private void queryFare() {
        try {
            int from = cboFrom.getSelectionModel().getSelectedIndex();
            int to = cboTo.getSelectionModel().getSelectedIndex();
            fare.setTrip(from, to);

            int quantity = Integer.parseInt(txtQuantity.getText().trim());
            boolean child = chkChild.isSelected();

            int single = fare.getFare(child);
            long total = fare.getTotalFare(child, quantity);

            hideError();
            updateRoute();
            lblDepart.setText(cboFrom.getValue());
            lblArrive.setText(cboTo.getValue());
            lblDirection.setText(fare.getDirection());
            lblType.setText(child ? "孩童票" : "全票");
            lblSingle.setText("NT$ " + format(single));
            lblAmount.setText(format(quantity) + " 張");
            lblTotal.setText(format(total));
        } catch (NumberFormatException ex) {
            showError("請輸入有效的整數張數！");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // 交換起訖站
    private void swapStations() {
        String from = cboFrom.getValue();
        cboFrom.setValue(cboTo.getValue());
        cboTo.setValue(from);
        clearResult();
    }

    private void clearResult() {
        updateRoute();
        hideError();
        lblDepart.setText(cboFrom.getValue());
        lblArrive.setText(cboTo.getValue());
        lblDirection.setText("尚未查詢");
        lblType.setText("—");
        lblSingle.setText("—");
        lblAmount.setText("—");
        lblTotal.setText("—");
    }

    private void showError(String message) {
        clearResult();
        lblError.setText("⚠  " + message);
        lblError.setManaged(true);
        lblError.setVisible(true);
    }

    private void hideError() {
        lblError.setManaged(false);
        lblError.setVisible(false);
    }

    private String format(long value) {
        return String.format(Locale.US, "%,d", value);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
