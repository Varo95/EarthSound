package com.EarthSound.controllers;

import com.EarthSound.App;
import com.EarthSound.models.DAO.SQL.UserDAO;
import com.EarthSound.models.beans.DataConnection;
import com.EarthSound.models.beans.User;
import com.EarthSound.utils.Dialog;
import com.EarthSound.utils.Tools;
import com.jfoenix.controls.JFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginController {
    @FXML
    private MenuItem menu_admin;
    @FXML
    private ImageView imageview;
    @FXML
    private TextField tfnick;
    @FXML
    private PasswordField tfpasswd;
    @FXML
    private JFXButton btn_registry, btn_login;
    private Tooltip toolTip;
    private static final DataConnection dc = Tools.loadXML();

    @FXML
    protected void initialize() {
        this.imageview.setImage(Tools.default_photo_user);
        //ToolTip to show password
        this.toolTip = new Tooltip();
        this.toolTip.setShowDelay(Duration.ZERO);
        this.toolTip.setAutoHide(false);
        this.toolTip.setMinWidth(50);
        //------------------------
        this.menu_admin.setOnAction(event -> {
            if (this.tfnick.getText().equals(dc.getUser()) && this.tfpasswd.getText().equals(dc.getPassword())) {
                this.tfnick.clear();
                this.tfpasswd.clear();
                App.loadScene(new Stage(), "admin", "Administración", true, true);
            }
        });
        this.tfnick.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) onClickLogin();
        });
        this.tfpasswd.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) onClickLogin();
        });
        this.btn_login.setOnAction(event -> onClickLogin());
        this.btn_registry.setOnAction(event -> onClickRegister());
    }

    /**
     * This method is used in view to show password user on GUI while click on the eyebutton
     */
    @FXML
    public void viewPwd() {
        Tools.showPassword(toolTip, tfpasswd);
    }

    private void onClickLogin() {
        if (!this.tfnick.getText().trim().isEmpty() && !this.tfpasswd.getText().trim().isEmpty()) {
            final User u = new User();
            u.setName(this.tfnick.getText().replace("\n", ""));
            u.setPassword(this.tfpasswd.getText().replace("\n", ""));
            if (UserDAO.checkUser(u)) {
                final UserDAO p = new UserDAO(u.getId());
                MainController.setUser(p);
                App.closeScene((Stage) this.tfnick.getScene().getWindow());
                App.loadScene(new Stage(), "main", " EarthSound", true, true);
                this.tfnick.clear();
                this.tfpasswd.clear();
            } else {
                Dialog.showError("Login incorrecto", "Usuario y contraseña incorrectos", "Si no recuerda su usuario y contraseña, regístrese de nuevo");
            }
        }
    }

    private void onClickRegister() {
        if (!this.tfnick.getText().trim().isEmpty() && !this.tfpasswd.getText().trim().isEmpty()) {
            final UserDAO u = new UserDAO();
            u.setName(this.tfnick.getText());
            u.setPassword(this.tfpasswd.getText());
            if (!UserDAO.checkUser(u)) {
                ProfileController.setActual_user(u);
                App.loadScene(new Stage(), "profile", " Crear cuenta", true, false);
                this.tfnick.clear();
                this.tfpasswd.clear();
            }
        }
    }

}
