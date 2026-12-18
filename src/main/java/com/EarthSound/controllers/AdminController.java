package com.EarthSound.controllers;

import com.EarthSound.interfaces.IBeans.IArtist;
import com.EarthSound.interfaces.IBeans.IDisc;
import com.EarthSound.interfaces.IBeans.IGenre;
import com.EarthSound.interfaces.IBeans.ISong;
import com.EarthSound.models.DAO.SQL.ArtistDAO;
import com.EarthSound.models.DAO.SQL.DiscDAO;
import com.EarthSound.models.DAO.SQL.GenreDAO;
import com.EarthSound.models.DAO.SQL.SongDAO;
import com.EarthSound.utils.Dialog;
import com.EarthSound.utils.Tools;
import com.jfoenix.controls.JFXButton;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;


public class AdminController {

    //------------------------------------------------------------------------
    private static ArtistDAO selected_artist_update, selected_artist_remove;
    private static DiscDAO selected_disc_update, selected_disc_remove;
    private static SongDAO selected_song_update, selected_song_remove;
    private static GenreDAO selected_genre_update, selected_genre_remove;
    //------------------------------ComboBoxLists------------------------------
    private List<ComboBox<IArtist>> artist_comboboxes;
    private List<ComboBox<IDisc>> disc_comboboxes;
    private List<ComboBox<ISong>> song_comboboxes;
    private List<ComboBox<IGenre>> genre_comboboxes;
    //C------------------Pestaña CREAR----------------------C
    @FXML
    private ImageView image_c_artist, image_c_disc;
    @FXML
    private TextField tf_c_artist_name, tf_c_artist_nationality, tf_c_artist_photoURL, tf_c_disc_name, tf_c_disc_photoURL, tf_c_song_duration, tf_c_song_name, tf_c_song_songURL, tf_c_genre_name;
    @FXML
    private JFXButton btn_c_artist_examine, btn_c_artist_save, btn_c_disc_examine, btn_c_disc_save, btn_c_song_examine, btn_c_song_download, btn_c_song_save, btn_c_song_play, btn_c_genre_save;
    @FXML
    private DatePicker dp_c_disc_pubdate;
    @FXML
    private ComboBox<IArtist> cb_c_disc_sl_artist, cb_c_song_sl_artist;
    @FXML
    private ComboBox<IDisc> cb_c_song_sl_disc;
    @FXML
    private ComboBox<IGenre> cb_c_song_sl_genre;


    //U------------------Pestaña ACTUALIZAR-----------------U
    @FXML
    private ComboBox<IArtist> cb_u_artist_sl_artist, cb_u_disc_sl_artist, cb_u_disc_sl_artist_in, cb_u_song_sl_artist, cb_u_song_sl_artist_in;
    @FXML
    private ImageView image_u_artist, image_u_disc;
    @FXML
    private TextField tf_u_artist_name, tf_u_artist_nationality, tf_u_artist_photoURL, tf_u_disc_name, tf_u_disc_photoURL, tf_u_song_duration, tf_u_song_name, tf_u_song_songURL, tf_u_genre_name;
    @FXML
    private JFXButton btn_u_artist_examine, btn_u_artist_update, btn_u_disc_examine, btn_u_disc_update, btn_u_song_examine, btn_u_song_update, btn_u_song_play, btn_u_genre_update;
    @FXML
    private ComboBox<IDisc> cb_u_disc_sl_disc, cb_u_song_sl_disc, cb_u_song_sl_disc_in;
    @FXML
    private DatePicker dp_u_disc_pubdate;
    @FXML
    private ComboBox<IGenre> cb_u_song_sl_genre, cb_u_genre_sl_genre;
    @FXML
    private ComboBox<ISong> cb_u_song_sl_song;

    //D------------------Pestaña ELIMINAR-------------------D
    @FXML
    private ComboBox<IArtist> cb_r_artist_sl_artist, cb_r_disc_sl_artist, cb_r_song_sl_artist;
    @FXML
    private TextField tf_r_artist_name, tf_r_artist_nationality, tf_r_artist_photoURL, tf_r_disc_name, tf_r_disc_photoURL, tf_r_song_duration, tf_r_song_name, tf_r_song_songURL, tf_r_genre_name;
    @FXML
    private ImageView image_r_artist, image_r_disc;
    @FXML
    private JFXButton btn_r_artist_examine, btn_r_artist_remove, btn_r_disc_examine, btn_r_disc_remove, btn_r_song_examine, btn_r_song_remove, btn_r_song_play, btn_r_genre_remove;
    @FXML
    private ComboBox<IDisc> cb_r_disc_sl_disc, cb_r_song_sl_disc, cb_r_song_sl_disc_in;
    @FXML
    private DatePicker dp_r_disc_pubdate;
    @FXML
    private ComboBox<ISong> cb_r_song_sl_song;
    @FXML
    private ComboBox<IGenre> cb_r_song_sl_genre, cb_r_genre_sl_genre;

    @FXML
    protected void initialize() {
        //Seteamos los valores iniciales
        this.image_c_artist.setImage(Tools.default_photo_user);
        this.image_u_artist.setImage(Tools.default_photo_user);
        this.image_r_artist.setImage(Tools.default_photo_user);
        this.image_c_disc.setImage(Tools.default_photo_disc);
        this.image_u_disc.setImage(Tools.default_photo_disc);
        this.image_r_disc.setImage(Tools.default_photo_disc);
        this.dp_c_disc_pubdate.setValue(LocalDate.now());
        //Ponemos los convertidores de los combobox de los artistas
        this.artist_comboboxes = new ArrayList<>(List.of(cb_c_disc_sl_artist, cb_c_song_sl_artist, cb_u_artist_sl_artist, cb_u_disc_sl_artist, cb_u_disc_sl_artist_in, cb_u_song_sl_artist, cb_u_song_sl_artist_in, cb_r_artist_sl_artist, cb_r_disc_sl_artist, cb_r_song_sl_artist));
        Tools.setComboBoxesforArtist(this.artist_comboboxes);
        //---------------------------------------------------------
        //Ponemos los convertidores de los combobox de los discos
        this.disc_comboboxes = new ArrayList<>(List.of(cb_c_song_sl_disc, cb_u_disc_sl_disc, cb_u_song_sl_disc, cb_u_song_sl_disc_in, cb_r_disc_sl_disc, cb_r_song_sl_disc, cb_r_song_sl_disc_in));
        Tools.setComboBoxesforDisc(this.disc_comboboxes);
        //---------------------------------------------------------
        //Ponemos los convertidores de los combobox de las canciones
        this.song_comboboxes = new ArrayList<>(List.of(cb_u_song_sl_song, cb_r_song_sl_song));
        Tools.setComboBoxesforSong(this.song_comboboxes);
        //-----------------------------------------------------------
        //Ponemos los convertidores de los combobox de los generos
        this.genre_comboboxes = new ArrayList<>(List.of(cb_c_song_sl_genre, cb_u_song_sl_genre, cb_u_genre_sl_genre, cb_r_song_sl_genre, cb_r_genre_sl_genre));
        Tools.setComboBoxesforGenre(this.genre_comboboxes);
        //-----------------------------------------------------------
        Tools.onlyDoubleValue(this.tf_c_song_duration);
        Tools.onlyDoubleValue(this.tf_u_song_duration);
        Tools.onlyDoubleValue(this.tf_r_song_duration);
        //Reactive tecnology, this is listening on text changes and try to set an image on imageview
        this.addListenersForImageViews(this.tf_c_artist_photoURL, this.image_c_artist, Tools.default_photo_user, this.tf_u_artist_photoURL, this.image_u_artist);
        this.addListenersForImageViews(this.tf_c_disc_photoURL, this.image_c_disc, Tools.default_photo_disc, this.tf_u_disc_photoURL, this.image_u_disc);
        //-------------------------------------------------------------------------------------------
        this.setExamineButtons(this.btn_c_artist_examine, this.tf_c_artist_photoURL, this.btn_c_disc_examine, this.tf_c_disc_photoURL);
        this.setExamineButtons(this.btn_u_artist_examine, this.tf_u_artist_photoURL, this.btn_u_disc_examine, this.tf_u_disc_photoURL);
        this.configureSongSourceButton(this.btn_c_song_examine, () -> Tools.selectFile(true), this.tf_c_song_songURL, this.tf_c_song_name, this.tf_c_song_duration, this.btn_c_song_play);
        this.configureSongSourceButton(this.btn_c_song_download, Tools::downloadSong, this.tf_c_song_songURL, this.tf_c_song_name, this.tf_c_song_duration, this.btn_c_song_play);
        this.configureSongSourceButton(this.btn_u_song_examine, () -> Tools.selectFile(true), this.tf_u_song_songURL, this.tf_u_song_name, this.tf_u_song_duration, this.btn_u_song_play);
        this.setValidatedAction(this.btn_c_artist_save, List.of(this.tf_c_artist_name, this.tf_c_artist_nationality, this.tf_c_artist_photoURL), () -> this.persistArtist(new ArtistDAO(), this.tf_c_artist_name, this.tf_c_artist_nationality, this.tf_c_artist_photoURL));
        this.setValidatedAction(this.btn_u_artist_update, List.of(this.tf_u_artist_name, this.tf_u_artist_nationality, tf_u_artist_photoURL), () -> this.persistArtist(selected_artist_update, this.tf_u_artist_name, this.tf_u_artist_nationality, this.tf_u_artist_photoURL));
        this.setValidatedAction(this.btn_c_disc_save, List.of(this.tf_c_disc_name, this.tf_c_disc_photoURL, this.dp_c_disc_pubdate.getEditor()), () -> this.persistDisc(new DiscDAO(), this.tf_c_disc_name, this.tf_c_disc_photoURL, this.dp_c_disc_pubdate, this.cb_c_disc_sl_artist));
        this.setValidatedAction(this.btn_u_disc_update, List.of(this.tf_u_disc_name, this.tf_u_disc_photoURL, this.dp_u_disc_pubdate.getEditor()), () -> this.persistDisc(selected_disc_update, this.tf_u_disc_name, this.tf_u_disc_photoURL, this.dp_u_disc_pubdate, this.cb_u_disc_sl_artist));
        this.setValidatedAction(this.btn_c_song_save, List.of(this.tf_c_song_name, this.tf_c_song_duration, this.tf_c_song_songURL), () -> this.persistSong(new SongDAO(), this.tf_c_song_name, this.tf_c_song_duration, this.tf_c_song_songURL, this.cb_c_song_sl_artist, this.cb_c_song_sl_disc, this.cb_c_song_sl_genre));
        this.setValidatedAction(this.btn_u_song_update, List.of(this.tf_u_song_name, this.tf_u_song_duration, this.tf_u_song_songURL), () -> this.persistSong(selected_song_update, this.tf_u_song_name, this.tf_u_song_duration, this.tf_u_song_songURL, this.cb_u_song_sl_artist, this.cb_u_song_sl_disc, this.cb_u_song_sl_genre));
        this.setValidatedAction(this.btn_c_genre_save, List.of(this.tf_c_genre_name), () -> this.persistGenre(new GenreDAO(), this.tf_c_genre_name));
        this.setValidatedAction(this.btn_u_genre_update, List.of(this.tf_u_genre_name), () -> this.persistGenre(selected_genre_update, this.tf_u_genre_name));
        this.btn_r_artist_remove.setOnAction(_ -> {
            if (selected_artist_remove != null) {
                selected_artist_remove.remove();
                this.deleteLocalFile(selected_artist_remove.getPhoto(), "Se consiguió eliminar la foto asociada al artista de la ruta relativa");
                Tools.setComboBoxesforArtist(artist_comboboxes);
                Dialog.showInformation("Éxito!", "Se borró correctamente", "El artista se pudo borrar correctamente");
                clear_r_artist();
            }
        });
        this.btn_r_disc_remove.setOnAction(_ -> {
            if (selected_disc_remove != null) {
                selected_disc_remove.remove();
                this.deleteLocalFile(selected_disc_remove.getPhoto(), "Se consiguió eliminar la foto asociada al disco de la ruta relativa");
                Dialog.showInformation("Éxito!", "Se borró correctamente", "El disco se pudo borrar correctamente");
                this.clear_r_disc();
            }
        });
        this.btn_r_song_remove.setOnAction(_ -> {
            if (selected_song_remove != null) {
                selected_song_remove.remove();
                this.deleteLocalFile(selected_song_remove.getSongURL(), "Se consiguió eliminar la canción asociada a la musica de la ruta relativa");
                Dialog.showInformation("Éxito!", "Se borró correctamente", "La canción se pudo borrar correctamente");
                this.clear_r_song();
            }
        });
        this.btn_r_genre_remove.setOnAction(_ -> {
            if (selected_genre_remove != null) {
                selected_genre_remove.remove();
                Dialog.showInformation("Éxito!", "Se borró correctamente", "El género se pudo borrar correctamente");
                this.clear_r_genre();
            }
        });
        this.addListenersOnComboBoxes();
    }

    private void configureSongSourceButton(final JFXButton button, final Supplier<String> source, final TextField urlField, final TextField nameField, final TextField durationField, final JFXButton playButton) {
        button.setOnAction(_ -> {
            final String file = source.get();
            urlField.setText(Objects.requireNonNullElse(file, ""));
            nameField.setText(Tools.getNameFileOfSound(file));
            Tools.refreshValuesOfSong(file, durationField, playButton);
        });
    }

    private void setValidatedAction(final JFXButton button, final List<TextField> fields, final Runnable action) {
        button.setOnAction(_ -> {
            if (Tools.checkTexts(fields)) {
                action.run();
            } else {
                Dialog.showWarning("Error", "Te has dejado un campo sin rellenar!", "Revisa que todos los campos están al menos rellenados");
            }
        });
    }

    private void deleteLocalFile(final String path, final String successMessage) {
        if (!path.startsWith("http")) {
            if (Tools.FileDelete(path)) {
                Dialog.showInformation("Exito!", "Hemos eliminado el archivo asociado", successMessage);
            } else {
                Dialog.showError("Error", "No se pudo eliminar", "Hubo un problema al eliminar la foto de la ruta relativa");
            }
        }
    }

    private void clear_r_artist() {
        this.cb_r_artist_sl_artist.getSelectionModel().select(null);
        this.image_r_artist.setImage(Tools.default_photo_user);
        this.tf_r_artist_name.clear();
        this.tf_r_artist_nationality.clear();
        this.tf_r_artist_photoURL.clear();
    }

    private void clear_r_disc() {
        this.cb_r_disc_sl_artist.getSelectionModel().select(null);
        this.image_r_disc.setImage(Tools.default_photo_disc);
        this.cb_r_disc_sl_disc.getSelectionModel().select(null);
        this.tf_r_disc_name.clear();
        this.tf_r_disc_photoURL.clear();
        this.dp_r_disc_pubdate.setValue(null);
    }

    private void clear_r_genre() {
        this.cb_r_genre_sl_genre.getSelectionModel().select(null);
        this.tf_r_genre_name.clear();
    }

    private void clear_r_song() {
        this.cb_r_song_sl_artist.getSelectionModel().select(null);
        this.cb_r_song_sl_disc.getSelectionModel().select(null);
        this.cb_r_song_sl_song.getSelectionModel().select(null);
        this.tf_r_song_songURL.clear();
        this.tf_r_song_duration.clear();
        this.tf_r_song_name.clear();
    }

    /**
     * This method is to configure examine buttons for both tabs (create and update)
     *
     * @param btn_artist_examine examine button of artist tab
     * @param tf_artist_photoURL textfield photoURL of artist tab
     * @param btn_disc_examine   examine button of disc tab
     * @param tf_disc_photoURL   textfield photoURL of disc tab
     */
    private void setExamineButtons(final JFXButton btn_artist_examine, final TextField tf_artist_photoURL, final JFXButton btn_disc_examine, final TextField tf_disc_photoURL) {
        btn_artist_examine.setOnAction(_ -> {
            final String file = Tools.selectFile(false);
            tf_artist_photoURL.setText((file == null) ? "" : file);
        });
        btn_disc_examine.setOnAction(_ -> {
            final String file = Tools.selectFile(false);
            tf_disc_photoURL.setText((file == null) ? "" : file);
        });
    }

    /**
     * This method is used to persist an artist with the params below
     *
     * @param artist                artist to persist
     * @param tf_artist_name        artist name textfield of the tab
     * @param tf_artist_nationality artist nationality textfield of the tab
     * @param tf_artist_photoURL    artist photoURL textfield of the tab
     */
    private void persistArtist(final ArtistDAO artist, final TextField tf_artist_name, final TextField tf_artist_nationality, final TextField tf_artist_photoURL) {
        if (!tf_artist_name.getText().trim().isEmpty() && !tf_artist_nationality.getText().trim().isEmpty() && !tf_artist_photoURL.getText().trim().isEmpty()) {
            artist.setName(tf_artist_name.getText());
            artist.setNationality(tf_artist_nationality.getText());
            artist.setPhoto(tf_artist_photoURL.getText());
            if (!tf_artist_photoURL.getText().startsWith("http")) {
                if (Tools.FileCopy(tf_artist_photoURL.getText(), "assets/artists/" + artist.getName() + tf_artist_photoURL.getText().substring(tf_artist_photoURL.getText().lastIndexOf(".")))) {
                    Dialog.showInformation("", "Exito al copiar la foto", "Hemos guardado una copia de tu foto en otra carpeta!");
                    artist.setPhoto("assets/artists/" + artist.getName() + tf_artist_photoURL.getText().substring(tf_artist_photoURL.getText().lastIndexOf(".")));
                }
            } else {
                Dialog.showInformation("¡Cuidado!", "Has metido una URL de internet", "No se hará una copia en local de dicha imagen, ¡Cuidado no te la borren del servidor!");
            }
            artist.persist();
            Tools.setComboBoxesforArtist(this.artist_comboboxes);
            Dialog.showInformation("", "Se creó correctamente", "El artista se ha guardado correctamente en la base de datos");
            tf_artist_name.clear();
            tf_artist_nationality.clear();
            tf_artist_photoURL.clear();
        } else {
            Dialog.showWarning("Error", "Los campos de texto son incorrectos", "Asegurese de haber metido bien el texto en los campos de nombre y/o foto y/o nacionalidad");
        }
    }

    /**
     * This method is used to persis a disc with the params below
     *
     * @param disc              disc to persist
     * @param tf_disc_name      disc name textfield of the tab
     * @param tf_disc_photoURL  disc photoURL textfield of the tab
     * @param dp_disc_pubdate   disc datepicker of the tab
     * @param cb_disc_sl_artist disc combobox(selected artist) of the tab
     */
    private void persistDisc(final DiscDAO disc, final TextField tf_disc_name, final TextField tf_disc_photoURL, final DatePicker dp_disc_pubdate, final ComboBox<IArtist> cb_disc_sl_artist) {
        if (!tf_disc_name.getText().trim().isEmpty() && !tf_disc_photoURL.getText().trim().isEmpty()) {
            disc.setName(tf_disc_name.getText());
            disc.setPhoto(tf_disc_photoURL.getText());
            if (!tf_disc_photoURL.getText().startsWith("http")) {
                if (Tools.FileCopy(tf_disc_photoURL.getText(), "assets/discs/" + disc.getName() + tf_disc_photoURL.getText().substring(tf_disc_photoURL.getText().lastIndexOf(".")))) {
                    Dialog.showInformation("", "Exito al copiar la foto", "Hemos guardado una copia de tu foto en otra carpeta!");
                    disc.setPhoto("assets/discs/" + disc.getName() + tf_disc_photoURL.getText().substring(tf_disc_photoURL.getText().lastIndexOf(".")));
                } else {
                    Dialog.showInformation("¡Cuidado!", "Has metido una URL de internet", "No se hará una copia en local de dicha imagen, ¡Cuidado no te la borren del servidor!");
                }
            }
            disc.setPublicationDate(dp_disc_pubdate.getValue());
            if (cb_disc_sl_artist.getValue() != null) {
                disc.setArtist(cb_disc_sl_artist.getValue());
                disc.persist();
                Tools.setComboBoxesforDisc(this.disc_comboboxes);
                Dialog.showInformation("", "Se creó/actualizó correctamente", "El disco se ha guardado correctamente en la base de datos");
                tf_disc_name.clear();
                tf_disc_photoURL.clear();
                dp_disc_pubdate.setValue(LocalDate.now());
            } else {
                Dialog.showInformation("Error", "No has seleccionado ningún artista", "Asegurate de seleccionarlo antes de guardar el disco");
            }
        } else {
            Dialog.showWarning("Error", "Los campos de texto son incorrectos", "Asegurese de haber metido bien el texto en los campos de nombre y/o foto");
        }

    }

    /**
     * This method is used to persis a disc with the params below
     *
     * @param song              song to persist
     * @param tf_song_name      song name textfield of the tab
     * @param tf_song_duration  song duration textfield of the tab
     * @param tf_song_songURL   song url textfield of the tab
     * @param cb_song_sl_artist song combobox artist of the tab
     * @param cb_song_sl_disc   song combobox disc of the tab
     * @param cb_song_sl_genre  song combobox genre of the tab
     */
    private void persistSong(final SongDAO song, final TextField tf_song_name, final TextField tf_song_duration, final TextField tf_song_songURL, final ComboBox<IArtist> cb_song_sl_artist, final ComboBox<IDisc> cb_song_sl_disc, final ComboBox<IGenre> cb_song_sl_genre) {
        if (!tf_song_name.getText().trim().isEmpty() && !tf_song_duration.getText().trim().isEmpty() && !tf_song_songURL.getText().trim().isEmpty()) {
            song.setName(tf_song_name.getText());
            song.setSongURL(tf_song_songURL.getText());
            if (!tf_song_songURL.getText().startsWith("http")) {
                if (Tools.FileCopy(tf_song_songURL.getText(), "assets/songs/" + song.getName() + tf_song_songURL.getText().substring(tf_song_songURL.getText().lastIndexOf(".")))) {
                    Dialog.showInformation("", "Exito al copiar la canción", "Hemos guardado una copia de tu foto en otra carpeta!");
                    song.setSongURL("assets/songs/" + song.getName() + tf_song_songURL.getText().substring(tf_song_songURL.getText().lastIndexOf(".")));
                } else {
                    Dialog.showInformation("¡Cuidado!", "Has metido una URL de internet", "No se hará una copia en local de dicha imagen, ¡Cuidado no te la borren del servidor!");
                }
            }
            song.setDuration(((Double) tf_song_duration.getTextFormatter().getValue()));
            if (cb_song_sl_artist.getValue() != null && cb_song_sl_disc.getValue() != null && cb_song_sl_genre.getValue() != null) {
                song.setDisc(cb_song_sl_disc.getValue());
                song.getDisc().setArtist(cb_song_sl_artist.getValue());
                song.setGenre(cb_song_sl_genre.getValue());
                song.persist();
                Tools.setComboBoxesforSong(this.song_comboboxes);
                tf_song_name.clear();
                tf_song_duration.clear();
                tf_song_songURL.clear();
                Dialog.showInformation("", "Se creó/actualizó correctamente", "La canción se ha guardado correctamente en la base de datos");
            } else {
                Dialog.showWarning("Cuidado", "Imposible actualizar/crear canción", "No has seleccionado ningún valor en algún combobox");
            }
        } else {
            Dialog.showWarning("Error", "No se pudo guardar la canción", "Falta por rellenar algún campo de texto, por favor revíselo");
        }
    }

    /**
     * This method is used to persist a genre with the params below
     *
     * @param genre         genre to persist
     * @param tf_genre_name genre name combobox of the tab
     */

    private void persistGenre(final GenreDAO genre, final TextField tf_genre_name) {
        if (!tf_genre_name.getText().trim().isEmpty()) {
            genre.setName(tf_genre_name.getText());
            genre.persist();
            Tools.setComboBoxesforGenre(this.genre_comboboxes);
            Dialog.showInformation("", "Se creó/actualizó correctamente", "El género se ha guardado correctamente en la base de datos");
            tf_genre_name.clear();
        }
    }

    /**
     * This method is used to add listeners on textFields to update the image on ImageViews
     *
     * @param createTextField TextField on create tab, that needs a listener
     * @param createImageView ImageView on create tab, that needs to update
     * @param default_photo   default photo to put into in case the file is not found
     * @param updateTextField TextField on update tab, that needs a listener
     * @param updateImageView ImageView on update tab, that needs to update
     */
    private void addListenersForImageViews(final TextField createTextField, final ImageView createImageView, final Image default_photo, final TextField updateTextField, final ImageView updateImageView) {
        createTextField.textProperty().addListener(_ -> {
            final Image i = Tools.getImage(createTextField.getText(), false);
            createImageView.setImage(Objects.requireNonNullElse(i, default_photo));
        });
        updateTextField.textProperty().addListener(_ -> {
            final Image i = Tools.getImage(updateTextField.getText(), false);
            updateImageView.setImage(Objects.requireNonNullElse(i, default_photo));
        });
    }

    /**
     * This method is used to inject all listener to comboboxes, to makes changes on another comboboxes when changing a value of one of them
     */
    private void addListenersOnComboBoxes() {
        this.addArtistComboBoxListeners(this.cb_c_song_sl_artist, this.cb_c_song_sl_disc);
        this.addArtistComboBoxListeners(this.cb_u_song_sl_artist, this.cb_u_song_sl_disc);
        this.addArtistComboBoxListeners(this.cb_u_song_sl_artist_in, this.cb_u_song_sl_disc_in);
        this.addArtistComboBoxListeners(this.cb_r_disc_sl_artist, this.cb_r_disc_sl_disc);
        this.addArtistComboBoxListeners(this.cb_r_song_sl_artist, this.cb_r_song_sl_disc);
        this.addArtistComboBoxListeners(this.cb_u_disc_sl_artist, this.cb_u_disc_sl_disc);
        this.onSelection(this.cb_u_artist_sl_artist, newValue -> {
            selected_artist_update = new ArtistDAO(newValue.getId());
            this.tf_u_artist_name.setText(newValue.getName());
            this.tf_u_artist_nationality.setText(newValue.getNationality());
            this.tf_u_artist_photoURL.setText(newValue.getPhoto());
        });
        this.onSelection(this.cb_u_disc_sl_disc, newValue -> {
            selected_disc_update = new DiscDAO(newValue.getId());
            this.tf_u_disc_name.setText(newValue.getName());
            this.tf_u_disc_photoURL.setText(newValue.getPhoto());
            this.dp_u_disc_pubdate.setValue(newValue.getPublicationDate());
            this.cb_u_disc_sl_artist_in.setDisable(true);
            this.cb_u_disc_sl_artist_in.getSelectionModel().select(this.cb_u_disc_sl_artist.getValue());
            this.cb_u_disc_sl_artist_in.setDisable(false);
        });
        this.onSelection(this.cb_u_song_sl_disc, disc -> refreshSongChoices(this.cb_u_song_sl_song, new DiscDAO(disc.getId())));
        this.onSelection(this.cb_r_song_sl_disc, disc -> refreshSongChoices(this.cb_r_song_sl_song, new DiscDAO(disc.getId())));
        this.onSelection(this.cb_u_song_sl_song, newValue -> {
            selected_song_update = new SongDAO(newValue.getId());
            this.tf_u_song_name.setText(newValue.getName());
            this.tf_u_song_duration.setText(newValue.getDuration() + "");
            this.tf_u_song_songURL.setText(newValue.getSongURL());
            Tools.refreshValuesOfSong(newValue.getSongURL(), this.tf_u_song_duration, this.btn_u_song_play);
            this.cb_u_song_sl_genre.setDisable(true);
            this.cb_u_song_sl_genre.getSelectionModel().select(newValue.getGenre());
            this.cb_u_song_sl_genre.setDisable(false);
            this.cb_u_song_sl_artist_in.setDisable(true);
            this.cb_u_song_sl_artist_in.getSelectionModel().select(newValue.getDisc().getArtist());
            this.cb_u_song_sl_artist_in.setDisable(false);
            this.cb_u_song_sl_disc_in.setDisable(true);
            this.cb_u_song_sl_disc_in.getSelectionModel().select(newValue.getDisc());
            this.cb_u_song_sl_disc_in.setDisable(false);
        });
        this.onSelection(this.cb_u_genre_sl_genre, newValue -> {
            selected_genre_update = new GenreDAO(newValue.getId());
            this.tf_u_genre_name.setText(newValue.getName());
        });
        this.onSelection(this.cb_r_artist_sl_artist, newValue -> {
            selected_artist_remove = new ArtistDAO(newValue.getId());
            this.tf_r_artist_name.setText(newValue.getName());
            this.tf_r_artist_nationality.setText(newValue.getNationality());
            this.tf_r_artist_photoURL.setText(newValue.getPhoto());
            this.image_r_artist.setImage(Tools.getImage(newValue.getPhoto(), false));
        });
        this.onSelection(this.cb_r_disc_sl_disc, newValue -> {
            selected_disc_remove = new DiscDAO(newValue.getId());
            this.tf_r_disc_name.setText(newValue.getName());
            this.tf_r_disc_photoURL.setText(newValue.getPhoto());
            this.dp_r_disc_pubdate.setValue(newValue.getPublicationDate());
            this.image_r_disc.setImage(Tools.getImage(newValue.getPhoto(), false));
        });
        this.onSelection(this.cb_r_song_sl_song, newValue -> {
            selected_song_remove = new SongDAO(newValue.getId());
            this.tf_r_song_name.setText(newValue.getName());
            this.tf_r_song_duration.setText(newValue.getDuration() + "");
            this.tf_r_song_songURL.setText(newValue.getSongURL());
            Tools.refreshValuesOfSong(newValue.getSongURL(), this.tf_r_song_duration, this.btn_r_song_play);
        });
        this.onSelection(this.cb_r_genre_sl_genre, newValue -> {
            selected_genre_remove = new GenreDAO(newValue.getId());
            this.tf_r_genre_name.setText(newValue.getName());
        });
    }

    private <T> void onSelection(final ComboBox<T> comboBox, final Consumer<T> action) {
        comboBox.getSelectionModel().selectedItemProperty().addListener((_, _, selected) -> {
            if (selected != null) action.accept(selected);
        });
    }

    private void addArtistComboBoxListeners(final ComboBox<IArtist> cb_sl_artist, final ComboBox<IDisc> cb_sl_disc) {
        this.onSelection(cb_sl_artist, artist -> this.refreshChoices(cb_sl_disc, new ArtistDAO(artist.getId()).getDiscs()));
    }

    private void refreshSongChoices(final ComboBox<ISong> songComboBox, final DiscDAO disc) {
        this.refreshChoices(songComboBox, disc.getSongs());
    }

    private <T> void refreshChoices(final ComboBox<T> comboBox, final Collection<? extends T> items) {
        comboBox.setDisable(true);
        comboBox.setItems(FXCollections.observableArrayList(items));
        comboBox.setDisable(false);
    }

}
