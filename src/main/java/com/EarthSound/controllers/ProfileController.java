package com.EarthSound.controllers;

import com.EarthSound.App;
import com.EarthSound.models.DAO.SQL.UserDAO;
import com.EarthSound.models.beans.User;
import com.EarthSound.utils.Dialog;
import com.EarthSound.utils.Tools;
import com.jfoenix.controls.JFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;

public class ProfileController {
    private static final String DEFAULT_PHOTO = "assets/user_default.png";
    private static String photo = "";
    private static User actualUser;
    private Tooltip toolTip;

    @FXML
    private ImageView iview_profile;
    @FXML
    private TextField tfnick;
    @FXML
    private PasswordField tfpasswd;
    @FXML
    private JFXButton btn_save, lock, btn_photo, btnpwd;

    @FXML
    protected void initialize() {
        if (actualUser.getId() == -1) {
            this.lock.setVisible(false);
            this.btn_save.setText("Registrarse");
        } else {
            this.tfnick.setDisable(true);
            this.tfpasswd.setDisable(true);
            this.iview_profile.setDisable(true);
            this.btn_photo.setDisable(true);
            this.btnpwd.setDisable(true);
        }
        //ToolTip to show password
        this.toolTip = new Tooltip();
        this.toolTip.setShowDelay(Duration.ZERO);
        this.toolTip.setAutoHide(false);
        this.toolTip.setMinWidth(50);
        //------------------------
        final Image i = Tools.getImage(actualUser.getPhoto(), false);
        this.iview_profile.setImage(Objects.requireNonNullElseGet(i, () -> Tools.getImage(DEFAULT_PHOTO, true)));
        this.tfnick.setText(actualUser.getName());
        this.tfpasswd.setText(actualUser.getPassword());
        //Photo Examine Button function declared here\/
        this.btn_photo.setOnAction(event -> {
            if (event.getEventType().getName().equals("ACTION")) {
                photo = Tools.selectFile(false);
                if (photo == null) {
                    this.iview_profile.setImage(Tools.getImage(DEFAULT_PHOTO, true));
                } else {
                    this.iview_profile.setImage(Tools.getImage(photo, false));
                }
            }
        });
        //------------------------------------------------------
        //Button save function declared here \/
        this.btn_save.setOnAction(_ -> {
            if (!this.tfnick.getText().trim().isEmpty() && !this.tfpasswd.getText().trim().isEmpty()) {
                actualUser.setName(this.tfnick.getText());
                actualUser.setPassword(this.tfpasswd.getText());
                if (!photo.isEmpty()) {
                    actualUser.setPhoto(photo);
                    if (Tools.FileCopy(photo, "assets/profile_photo/" + actualUser.getName() + photo.substring(photo.lastIndexOf(".")))) {
                        Dialog.showInformation("", "Exito al copiar la foto", "Hemos guardado una copia de tu foto en otra carpeta!");
                        actualUser.setPhoto("assets/profile_photo/" + actualUser.getName() + photo.substring(photo.lastIndexOf(".")));
                    }
                }
                ((UserDAO) actualUser).persist();
                if(this.btn_save.getText().equals("Registrarse")){
                    Dialog.showInformation("¡Éxito!","Te has registrado correctamente","Te devolvemos a la página de Login, ahora puedes iniciar sesión con tus credenciales!");
                }else{
                    Dialog.showInformation("¡Éxito!","Tus datos se han actualizado","");
                }
                App.closeScene((Stage) this.tfnick.getScene().getWindow());
            }
        });
        //--------------------------------------------------------
        //Button lock function declared here \/
        this.lock.setOnAction(_ -> {
            if (Dialog.showConfirmation("¿Desbloquear?", "¿Desea realizar cambios en su perfil?", "")) {
                final User u = new User();
                u.setName(this.tfnick.getText());
                u.setPassword(Dialog.showDialogString("Cuidado", "Para verificar que es ud, le pedimos otra vez la contraseña", "Introduzca su contraseña actual", ""));
                if (u.getPassword() != null) {
                    if (UserDAO.checkUser(u)) {
                        this.tfpasswd.clear();
                        this.tfnick.setDisable(false);
                        this.tfpasswd.setDisable(false);
                        this.iview_profile.setDisable(false);
                        this.btn_photo.setDisable(false);
                        this.btnpwd.setDisable(false);
                    } else {
                        Dialog.showError("Error", "Error en la contraseña", "No coinciden las contraseñas");
                    }
                }
            } else {
                this.tfnick.setDisable(true);
                this.tfpasswd.setDisable(true);
                this.iview_profile.setDisable(true);
                this.btn_photo.setDisable(true);
                this.btnpwd.setDisable(true);
            }
        });
        //---------------------------------------------------------
    }

    @FXML
    public void viewPwd() {
        Tools.showPassword(this.toolTip, this.tfpasswd);
    }

    public static void setActualUser(final User u) {
        actualUser = u;
    }
}
