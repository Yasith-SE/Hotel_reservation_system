package controller;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXRadioButton;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import model.RoomDetails;

import java.net.URL;
import java.sql.*;


import java.util.ResourceBundle;

public class RoomManagementFormController implements Initializable {

    ObservableList <RoomDetails> roomDetails = FXCollections.observableArrayList();
    ObservableList <RoomDetails> orderList = FXCollections.observableArrayList();

    @FXML
    private JFXRadioButton availableRadio;

    @FXML
    private JFXButton btnAdd;

    @FXML
    private JFXButton btnClear;

    @FXML
    private JFXButton btnDelete;

    @FXML
    private JFXButton btnUpdate;

    @FXML
    private TableColumn<?, ?> colDescription;

    @FXML
    private TableColumn<?, ?> colPricePerNight;

    @FXML
    private TableColumn<?, ?> colRoomNumber;

    @FXML
    private TableColumn<?, ?> colRoomStatus;

    @FXML
    private TableColumn<?, ?> colRoomType;

    @FXML
    private JFXComboBox<String> roomTypeCombo;

    @FXML
    private TableView<RoomDetails> tblRoomDetails;

    @FXML
    private JFXTextArea txtDescription;

    @FXML
    private JFXTextField txtPricePerNight;

    @FXML
    private JFXTextField txtRoomNumber;

    @FXML
    public JFXRadioButton maintenanceRadio;

    @FXML
    private JFXRadioButton unavailableRadio;

    @FXML
    void btnAddOnAction(ActionEvent event) {

        int roomNumber = Integer.parseInt(txtRoomNumber.getText());
        String roomType = roomTypeCombo.getValue();
        double pricePerNight = Double.parseDouble(txtPricePerNight.getText());
        String description = txtDescription.getText();
        String roomStatus = checkRoomStatus();


        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_reservation","root","1234");
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO rooms(room_number, room_type, price_per_night, description, room_status) VALUES(?,?,?,?,?);");

            preparedStatement.setObject(1,roomNumber);
            preparedStatement.setObject(2,roomType);
            preparedStatement.setObject(3,pricePerNight);
            preparedStatement.setObject(4,description);
            preparedStatement.setObject(5,roomStatus);

            preparedStatement.executeUpdate();

            loadRoomDetails();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        txtRoomNumber.setText(null);
        roomTypeCombo.getSelectionModel().clearSelection();
        txtPricePerNight.setText(null);
        txtDescription.setText(null);
        availableRadio.setSelected(false);
        unavailableRadio.setSelected(false);
        maintenanceRadio.setSelected(false);

    }

    @FXML
    void btnClearOnAction(ActionEvent event) {
        txtRoomNumber.setText(null);
        roomTypeCombo.getSelectionModel().clearSelection();
        txtPricePerNight.setText(null);
        txtDescription.setText(null);
        availableRadio.setSelected(false);
        unavailableRadio.setSelected(false);
        maintenanceRadio.setSelected(false);

    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {

        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_reservation","root","1234");
            PreparedStatement preStatement = connection.prepareStatement("DELETE FROM rooms WHERE room_number = ?");
            preStatement.setObject(1,txtRoomNumber.getText());
            preStatement.executeUpdate();

            loadRoomDetails();

        } catch (SQLException e) {

        }

    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
//        int roomNumber = Integer.parseInt(txtRoomNumber.getText());
//        String roomType = roomTypeCombo.getValue();
//        double pricePerNight = Double.parseDouble(txtPricePerNight.getText());
//        String description = txtDescription.getText();
//        String roomSelect = checkRoomStatus();
//
//        String Sqll = "UPDATE rooms SET room_number = ?, room_type = ?, price_per_night = ?, description = ?, room_status = ? WHERE customer_id";
//        try {
//            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_reservation","root","1234");
//            PreparedStatement preparedStatement = connection.prepareStatement(Sqll);
//
//            preparedStatement.setObject(1,roomNumber);
//            preparedStatement.setObject(2,roomType);
//            preparedStatement.setObject(3,pricePerNight);
//            preparedStatement.setObject(4,description);
//            preparedStatement.setObject(5,roomSelect);
//
//            preparedStatement.executeUpdate();
//
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }


    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

//        ------initialize roomTypeCombo-------
        ObservableList<String> roomTypes = FXCollections.observableArrayList(
                "Single",
                "Double",
                "Suite"
        );
        roomTypeCombo.setItems(roomTypes);
//        ----------------------------------------

//        ------set toggleGroup for radiobuttons------
        ToggleGroup roomStatusToggleGroup = new ToggleGroup();

        availableRadio.setToggleGroup(roomStatusToggleGroup);
        unavailableRadio.setToggleGroup(roomStatusToggleGroup);
        maintenanceRadio.setToggleGroup(roomStatusToggleGroup);
//        --------------------------------------------

//        ------set table details----------



        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colRoomType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colPricePerNight.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colRoomStatus.setCellValueFactory(new PropertyValueFactory<>("roomStatus"));

        loadRoomDetails();

        tblRoomDetails.getSelectionModel().selectedItemProperty().addListener((observable,oldValue,newValue) -> {
            if(newValue != null){
                setSelectedValue(newValue);
            }
        });

    }

    //----------------------------------------------------------
    private void setSelectedValue(RoomDetails selectedValue){
        txtRoomNumber.setText(String.valueOf(selectedValue.getRoomNumber()));
        roomTypeCombo.setValue(selectedValue.getRoomType());
        txtPricePerNight.setText(String.valueOf(selectedValue.getPricePerNight()));
        txtDescription.setText(selectedValue.getDescription());

        if(selectedValue.getRoomStatus().equals("Available")){
            availableRadio.setSelected(true);
        }
        if(selectedValue.getRoomStatus().equals("Booked")){
            unavailableRadio.setSelected(true);
        }
        if(selectedValue.getRoomStatus().equals("Maintenance")){
            maintenanceRadio.setSelected(true);
        }


    }

    private void loadRoomDetails(){

        roomDetails.clear();

        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_reservation","root","1234");
            PreparedStatement preparedStatement = connection.prepareStatement("Select * FROM rooms;");
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                roomDetails.add(new RoomDetails(
                        resultSet.getInt("room_number"),
                        resultSet.getString("room_type"),
                        resultSet.getDouble("price_per_night"),
                        resultSet.getString("description"),
                        resultSet.getString("room_status")
                        )
                );
            }

//            System.out.println(roomDetails);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        tblRoomDetails.setItems(roomDetails);
    }

    private String checkRoomStatus(){
        if(availableRadio.isSelected()){
            return "Available";
        }else if(maintenanceRadio.isSelected()){
            return "Maintenance";
        }
        return "UnAvailable";
    }

}
