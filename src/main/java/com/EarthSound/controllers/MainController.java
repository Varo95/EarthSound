package com.EarthSound.controllers;

import com.EarthSound.App;
import com.EarthSound.interfaces.IBeans.IArtist;
import com.EarthSound.interfaces.IBeans.IComment;
import com.EarthSound.interfaces.IBeans.IDisc;
import com.EarthSound.interfaces.IBeans.IPlayList;
import com.EarthSound.interfaces.IBeans.ISong;
import com.EarthSound.interfaces.IBeans.IUser;
import com.EarthSound.models.DAO.SQL.ArtistDAO;
import com.EarthSound.models.DAO.SQL.CommentDAO;
import com.EarthSound.models.DAO.SQL.DiscDAO;
import com.EarthSound.models.DAO.SQL.PlayListDAO;
import com.EarthSound.models.DAO.SQL.SongDAO;
import com.EarthSound.models.DAO.SQL.UserDAO;
import com.EarthSound.models.beans.Song;
import com.EarthSound.utils.Dialog;
import com.EarthSound.utils.Tools;
import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXSlider;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaPlayer.Status;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainController {

    private static UserDAO actual_user;
    private static MediaPlayer mp_actual_song;

    private FilteredList<IArtist> flArtist;
    private FilteredList<IPlayList> flPlayList;

    private double actual_volume;

    // Estado de reproducción
    private Duration duration;
    private boolean autonext = false;
    private boolean atEndOfMedia = false;
    private final boolean repeat = false;

    @FXML
    private GridPane searchgrid;
    @FXML
    private TabPane tabpane;
    @FXML
    private JFXButton btn_search, btn_play, btn_sound, btn_prev, btn_next, btn_myPL, btn_sendComment, btn_start;
    @FXML
    private ImageView iview_profile, iview_album_playing, image_actual_artist, image_actual_disc;
    @FXML
    private ComboBox<String> combobox_profile;
    @FXML
    private Label lb_current_song, name_actual_artist, nationality_actual_artist, pub_actual_disc, name_actual_disc, genre_actual_song, nrep_actual_song, duration_actual_song;
    @FXML
    private JFXSlider slider_volume, slider_seek;
    @FXML
    private TextField tf_search, tf_comment;
    @FXML
    private ComboBox<String> cb_search, cb_playlists;
    @FXML
    private TableColumn<IArtist, String> column_artist;
    @FXML
    private TableColumn<IDisc, String> column_discs;
    @FXML
    private TableColumn<IPlayList, String> tc_pl_name, tc_pl_desc, tc_pl_creator;
    @FXML
    private TableColumn<ISong, String> column_songs, tc_song_name;
    @FXML
    private TableColumn<IComment, String> tc_comment_user, tc_comment_date, tc_comment_comment;
    @FXML
    private TableView<IPlayList> table_playlist;
    @FXML
    private TableView<IArtist> table_artists;
    @FXML
    private TableView<IDisc> table_discs;
    @FXML
    private TableView<ISong> table_songs;
    @FXML
    private TableView<ISong> table_pl_songs;
    @FXML
    private TableView<IComment> table_comments;
    @FXML
    private TableColumn<IPlayList, String> tc_pl_n_subs;

    @FXML
    protected void initialize() {
        this.configureTables();
        this.configureSearchbar();
        this.configurePrevAndNext();
        //Search bar, show and hide
        this.searchgrid.setVisible(false);
        this.searchgrid.setPrefHeight(0);
        BorderPane.setMargin(this.searchgrid, new Insets(0, 0, 0, 0));
        this.btn_search.setOnAction(_ -> {
            this.searchgrid.setVisible(!searchgrid.isVisible());
            if (!this.searchgrid.isVisible()) {
                BorderPane.setMargin(this.searchgrid, new Insets(0, 0, 0, 0));
                this.searchgrid.setPrefHeight(0);
            } else {
                BorderPane.setMargin(this.searchgrid, new Insets(10, 10, 10, 10));
                this.searchgrid.setPrefHeight(25.6);
            }
        });
        //----------------
        this.btn_myPL.setOnAction(_ -> {
            UserPlayListController.setActual_user(actual_user);
            App.loadScene(new Stage(), "myplaylists", "Mis PlayLists", false, true);
            this.configureTables();
        });
        final Image i = Tools.getImage(actual_user.getPhoto(), false);
        this.iview_profile.setImage(Objects.requireNonNullElse(i, Tools.default_photo_user));
        this.iview_album_playing.setImage(Tools.getImage("assets/disc_default.png", true));
        this.combobox_profile.setItems(FXCollections.observableArrayList(new ArrayList<>(List.of("Ver perfil", "Cerrar Sesión", "Salir"))));
        this.cb_search.setItems(FXCollections.observableArrayList(new ArrayList<>(List.of("Artista", "PlayList"))));
        this.cb_playlists.setItems(FXCollections.observableArrayList(new ArrayList<>(List.of("Todas las Playist", "Mis PlayLists"))));
        this.cb_playlists.getSelectionModel().select("Todas las PlayList");
        this.cb_search.getSelectionModel().select("Artista");
        this.combobox_profile.setPromptText(actual_user.getName());
        //This is used to NOT update the combobox promptText when value changes
        this.combobox_profile.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(final String item, final boolean empty) {
                super.updateItem(item, empty);
                setText(actual_user.getName());
            }
        });
        //-----------------------------Combobox Perfil-----------------------------------
        this.combobox_profile.getSelectionModel().selectedItemProperty().addListener(_ -> {
            if (this.combobox_profile.getSelectionModel().getSelectedItem() != null) {
                if (this.combobox_profile.getSelectionModel().getSelectedItem().equals("Ver perfil")) {
                    ProfileController.setActualUser(actual_user);
                    App.loadScene(new Stage(), "profile", "Perfil", true, false);
                    this.combobox_profile.getSelectionModel().select(null);
                } else if (this.combobox_profile.getSelectionModel().getSelectedItem().equals("Cerrar Sesión")) {
                    this.stopSong();
                    App.closeScene((Stage) this.combobox_profile.getScene().getWindow());
                    App.loadScene(new Stage(), "login", "EarthSound", false, false);
                } else if (this.combobox_profile.getSelectionModel().getSelectedItem().equals("Salir")) {
                    this.stopSong();
                    App.closeScene((Stage) this.combobox_profile.getScene().getWindow());
                }
            }
        });
        //-------------------------------------------
        this.marqueeAnimation();
        this.configureSubAndUnsubButtonsColumn();
    }

    private void marqueeAnimation() {
        Label label = this.lb_current_song;

    }

    /**
     * This method is called when doubleclick on a Song on table, loading the media
     *
     * @param s Song to update
     */
    private void updateSongValues(final Song s) {
        if (s != null) {
            mp_actual_song = Tools.getSound(s.getSongURL(), false);
            //Slider Volume Control
            this.slider_volume.setOrientation(Orientation.HORIZONTAL);
            this.slider_volume.valueProperty().addListener(_ -> {
                if (this.slider_volume.isValueChanging())
                    mp_actual_song.setVolume(this.slider_volume.getValue() / 100.0);
            });
            this.btn_sound.setOnAction(_ -> {
                if (mp_actual_song != null) {
                    if (mp_actual_song.getStatus().equals(Status.PLAYING)) {
                        if (this.slider_volume.getValue() != 0) {
                            this.actual_volume = this.slider_volume.getValue();
                            this.slider_volume.setValue(0);
                            mp_actual_song.setVolume(0);
                            this.btn_sound.setText("🔇");
                        } else {
                            this.slider_volume.setValue(this.actual_volume);
                            mp_actual_song.setVolume(this.actual_volume);
                            this.btn_sound.setText("🔊");
                        }
                    }
                }
            });
            //---------------------
            //Slider Seek Control
            this.slider_seek.setOrientation(Orientation.HORIZONTAL);
            this.slider_seek.valueProperty().addListener(_ -> {
                if (this.slider_seek.isValueChanging())
                    mp_actual_song.seek(duration.multiply(this.slider_seek.getValue() / 100.0));
            });
            //---------------------
            this.iview_album_playing.setImage(Tools.getImage(s.getDisc().getPhoto(), false));
            this.lb_current_song.setText(s.getName());
            this.btn_play.setOnAction(_ -> {
                final Status status = mp_actual_song.getStatus();
                if (status == Status.UNKNOWN || status == Status.HALTED)
                    return;
                if (status == Status.PAUSED || status == Status.READY || status == Status.STOPPED) {
                    if (this.atEndOfMedia) {
                        mp_actual_song.seek(mp_actual_song.getStartTime());
                        this.slider_seek.setValue(0);
                        this.atEndOfMedia = false;
                    }
                    mp_actual_song.play();
                } else {
                    mp_actual_song.pause();
                }
            });
            mp_actual_song.currentTimeProperty().addListener(_ -> updateValues());
            mp_actual_song.setOnReady(() -> {
                this.duration = mp_actual_song.getMedia().getDuration();
                updateValues();
                if (this.autonext) {
                    this.btn_play.fire();
                    this.autonext = false;
                }
            });
            mp_actual_song.setOnPlaying(() -> this.btn_play.setText("⏸"));
            mp_actual_song.setOnPaused(() -> this.btn_play.setText("▶"));
            mp_actual_song.setCycleCount(this.repeat ? MediaPlayer.INDEFINITE : 1);
            mp_actual_song.setOnEndOfMedia(() -> {
                if (!this.repeat) {
                    this.btn_play.setText("▶");
                    this.atEndOfMedia = true;
                }
                final SongDAO count = new SongDAO(s.getId());
                count.setNPlays(s.getNPlays() + 1);
                mp_actual_song.seek(mp_actual_song.getStartTime());
                this.slider_seek.setValue(0);
                this.autonext = true;
                this.btn_next.fire();
            });
        }
    }

    /**
     * This method update the values of javafx elements that are assigned to sounds
     */
    private void updateValues() {
        if (this.lb_current_song != null && this.slider_seek != null && this.slider_volume != null) {
            Platform.runLater(() -> {
                this.slider_seek.setDisable(duration.isUnknown());
                if (!this.slider_seek.isDisabled() && this.duration.greaterThan(Duration.ZERO) && !this.slider_seek.isValueChanging())
                    this.slider_seek.setValue(mp_actual_song.getCurrentTime().divide(this.duration.toMillis()).toMillis() * 100.0);
                if (!slider_volume.isValueChanging())
                    this.slider_volume.setValue((int) Math.round(mp_actual_song.getVolume() * 100));
                this.slider_seek.setValueFactory(_ -> Bindings.createStringBinding(() -> (Tools.formatTime(mp_actual_song.getCurrentTime(), this.duration)), this.slider_seek.valueProperty()));
            });
        }
    }

    /**
     * This method is used to set the actual user of this window
     *
     * @param u user to be set
     */
    public static void setUser(final UserDAO u) {
        actual_user = u;
    }

    private void configureTables() {
        this.column_artist.setCellValueFactory(eachArtist -> new SimpleStringProperty(eachArtist.getValue().getName()));
        this.column_discs.setCellValueFactory(eachDisc -> new SimpleStringProperty(eachDisc.getValue().getName()));
        this.column_songs.setCellValueFactory(eachSong -> new SimpleStringProperty(eachSong.getValue().getName()));
        this.tc_song_name.setCellValueFactory(eachSong -> new SimpleStringProperty(eachSong.getValue().getName()));
        this.tc_pl_name.setCellValueFactory(eachPlayList -> new SimpleStringProperty(eachPlayList.getValue().getName()));
        this.tc_pl_desc.setCellValueFactory(eachPlayList -> new SimpleStringProperty(eachPlayList.getValue().getDescription()));
        this.tc_pl_creator.setCellValueFactory(eachPlayList -> new SimpleStringProperty(eachPlayList.getValue().getCreator().getName()));
        this.tc_comment_user.setCellValueFactory(eachComment -> new SimpleStringProperty(eachComment.getValue().getUser().getName()));
        this.tc_comment_date.setCellValueFactory(eachComment -> new SimpleStringProperty(eachComment.getValue().getTime().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))));
        this.tc_comment_comment.setCellValueFactory(eachComment -> new SimpleStringProperty(eachComment.getValue().getComment()));
        this.tc_pl_n_subs.setCellValueFactory(eachPlayList -> new SimpleStringProperty(eachPlayList.getValue().getNSubs() + ""));
        this.flArtist = new FilteredList<>(FXCollections.observableArrayList(ArtistDAO.listAll()), _ -> true);
        this.flPlayList = new FilteredList<>(FXCollections.observableArrayList(PlayListDAO.listAll()), _ -> true);
        this.table_artists.setItems(this.flArtist);
        this.table_playlist.setItems(this.flPlayList);
        this.table_playlist.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                final PlayListDAO d = new PlayListDAO(this.table_playlist.getSelectionModel().getSelectedItem().getId());
                this.table_pl_songs.setItems(null);
                this.table_pl_songs.setItems(FXCollections.observableArrayList(d.getPlayList()));
                this.table_comments.setItems(null);
                this.btn_sendComment.setDisable(true);
                this.table_comments.setItems(FXCollections.observableArrayList(d.getComments()));
                this.btn_sendComment.setDisable(false);
            }
        });
        this.table_pl_songs.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                final SongDAO s = new SongDAO(this.table_pl_songs.getSelectionModel().getSelectedItem().getId());
                this.updateSongLabels(s);
                this.image_actual_artist.setImage(Tools.getImage(s.getDisc().getArtist().getPhoto(), false));
                this.name_actual_artist.setText("Nombre: " + s.getDisc().getArtist().getName());
                this.nationality_actual_artist.setText("Nacionalidad: " + s.getDisc().getArtist().getNationality());
                this.image_actual_disc.setImage(Tools.getImage(s.getDisc().getPhoto(), false));
                this.pub_actual_disc.setText("Año: " + s.getDisc().getPublicationDate().getYear());
                this.name_actual_disc.setText("Nombre: " + s.getDisc().getName());
                this.updateSongLabels(s);
            }
        });
        this.table_pl_songs.setRowFactory(_ -> {
            final TableRow<ISong> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                final SongDAO s = new SongDAO(row.getItem().getId());
                this.updateSongLabels(s);
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    this.stopSong();
                    this.updateSongValues(s);
                    mp_actual_song.play();
                }
            });
            return row;
        });
        this.column_artist.setCellFactory(_ -> {
            TableCell<IArtist, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                }
            };
            cell.setOnMouseClicked(_ -> {
                if (!cell.isEmpty()) {
                    final ArtistDAO a = new ArtistDAO(this.table_artists.getSelectionModel().getSelectedItem().getId());
                    this.image_actual_artist.setImage(Tools.getImage(a.getPhoto(), false));
                    this.name_actual_artist.setText("Nombre: " + a.getName());
                    this.nationality_actual_artist.setText("Nacionalidad: " + a.getNationality());
                    this.table_discs.setItems(FXCollections.observableArrayList(a.getDiscs()));
                    this.table_songs.setItems(null);
                    this.clearLabelsDisc();
                    this.clearLabelsSong();
                }
            });
            return cell;
        });
        this.column_discs.setCellFactory(_ -> {
            TableCell<IDisc, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(final String item, final boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                }
            };
            cell.setOnMouseClicked(_ -> {
                if (!cell.isEmpty()) {
                    final DiscDAO d = new DiscDAO(this.table_discs.getSelectionModel().getSelectedItem().getId());
                    this.image_actual_disc.setImage(Tools.getImage(d.getPhoto(), false));
                    this.pub_actual_disc.setText("Año: " + d.getPublicationDate().getYear());
                    this.image_actual_artist.setImage(Tools.getImage(d.getArtist().getPhoto(), false));
                    this.name_actual_artist.setText("Nombre: " + d.getArtist().getName());
                    this.nationality_actual_artist.setText("Nacionalidad: " + d.getArtist().getNationality());
                    this.table_songs.setItems(FXCollections.observableArrayList(d.getSongs()));
                    this.name_actual_disc.setText("Nombre: " + d.getName() + "\nNumero de reproducciones: " + d.getnDiscPlay());
                    this.clearLabelsSong();
                }
            });
            return cell;
        });
        this.column_songs.setCellFactory(_ -> {
            TableCell<ISong, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(final String item, final boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                }
            };
            cell.setOnMouseClicked(event -> {
                if (event.getClickCount() > 1) {
                    if (!cell.isEmpty()) {
                        final SongDAO s = new SongDAO(this.table_songs.getSelectionModel().getSelectedItem().getId());
                        this.stopSong();
                        this.updateSongValues(s);
                        mp_actual_song.play();
                        this.updateSongLabels(s);
                    }
                }
            });
            return cell;
        });
        this.cb_playlists.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                if (newValue.equals("Mis PlayLists")) {
                    this.table_playlist.setItems(null);
                    this.table_playlist.setItems(FXCollections.observableArrayList(actual_user.getSubPL()));
                    this.table_comments.setItems(null);
                    this.table_pl_songs.setItems(null);
                    this.table_playlist.refresh();
                    Dialog.showInformation("Pestaña PlayList actualizada", "Ahora te mostraré tus playlists", "¡Encontrarás las que estás suscrito y las que has creado!");
                } else if (newValue.equals("Todas las PlayList")) {
                    this.table_playlist.setItems(null);
                    this.table_playlist.setItems(FXCollections.observableArrayList(PlayListDAO.listAll()));
                    this.table_comments.setItems(null);
                    this.table_pl_songs.setItems(null);
                    this.table_playlist.refresh();
                    Dialog.showInformation("Pestaña PlayList actualizada", "Ahora te mostraré todas las playlists", "¡Puedes suscribirte a las que te gusten!");
                }
            }
        });
        this.btn_start.setOnAction(_ -> Tools.unKnow());
        this.table_playlist.refresh();
        this.table_artists.refresh();
        //Configure Send Button and TextField to put comments while enter or send is pressed
        this.btn_sendComment.setOnAction(_ -> this.onClickSendComment());
        this.tf_comment.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) this.onClickSendComment();
        });
        //---------------------------------------------------------------------------------
    }

    /**
     * This method is used to create subscribe and unsubscribe buttons on the tableview of playlists
     */
    private void configureSubAndUnsubButtonsColumn() {
        //Columna para boton suscribirse y desuscribirse
        final TableColumn<IPlayList, Void> colBtnSub_unSub = new TableColumn<>("Sub/UnSub");
        colBtnSub_unSub.setStyle("-fx-alignment: CENTER;");
        Callback<TableColumn<IPlayList, Void>, TableCell<IPlayList, Void>> cellFactoryS = new Callback<>() {
            @Override
            public TableCell<IPlayList, Void> call(TableColumn<IPlayList, Void> param) {
                return new TableCell<>() {
                    private final JFXButton btn = new JFXButton();

                    @Override
                    public void updateItem(final Void item, final boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            this.setGraphic(null);
                        } else {
                            if (getTableView().getItems().get(getIndex()).getCreator().getId() == actual_user.getId()) {
                                this.setGraphic(null);
                                this.setText("¡Eres el creador!");
                            } else {
                                final PlayListDAO pl = new PlayListDAO(getTableView().getItems().get(getIndex()).getId());
                                final List<IUser> sub_list = pl.getSubs();
                                if (sub_list != null && !sub_list.isEmpty()) {
                                    if (sub_list.contains(actual_user)) {
                                        this.btn.setText("❎");
                                        this.btn.setStyle("-fx-background-color: rgb(241,65,65);");
                                        this.setGraphic(this.btn);
                                        this.btn.setOnAction(_ -> {
                                            if (actual_user.unSubscribe(pl))
                                                Dialog.showInformation("¡Éxito!", "Has cancelado tu suscripcion", "Dejaste de seguir la lista: " + pl.getName());
                                            table_playlist.setItems(FXCollections.observableArrayList(PlayListDAO.listAll()));
                                            table_playlist.refresh();
                                        });
                                    }
                                } else {
                                    this.btn.setText("✅");
                                    this.btn.setStyle("-fx-background-color: rgb(132,227,70);");
                                    setGraphic(this.btn);
                                    this.btn.setOnAction(_ -> {
                                        if (actual_user.subscribe(pl))
                                            Dialog.showInformation("¡Éxito!", "Te has suscrito", "Ahora sigues la lista: " + pl.getName());
                                        table_playlist.setItems(FXCollections.observableArrayList(PlayListDAO.listAll()));
                                        table_playlist.refresh();
                                    });
                                }
                            }
                        }
                    }
                };
            }
        };
        colBtnSub_unSub.setCellFactory(cellFactoryS);
        this.table_playlist.getColumns().add(colBtnSub_unSub);
    }

    /**
     * This method is called when we need to put a comment on a PlayList
     */
    private void onClickSendComment() {
        if (!this.tf_comment.getText().trim().isEmpty()) {
            if (this.table_playlist.getSelectionModel().getSelectedItem() != null && this.table_comments.getItems() != null) {
                final CommentDAO c = new CommentDAO();
                c.setUser(actual_user);
                c.setTime(LocalDateTime.now());
                c.setComment(this.tf_comment.getText().replace("\n", ""));
                c.setPlayList(this.table_playlist.getSelectionModel().getSelectedItem());
                c.persist();
                this.tf_comment.clear();
                this.table_comments.getItems().add(c);
                this.table_comments.refresh();
            }
        }
    }

    /**
     * With this method is used to configure search with the combobox value
     */
    private void configureSearchbar() {
        this.tf_search.setPromptText("Busca aquí!");
        this.tf_search.textProperty().addListener((_, _, newValue) -> {
            switch (this.cb_search.getValue()) {
                case "Artista" -> {
                    this.flArtist.setPredicate(a -> a.getName().toLowerCase().contains(newValue.toLowerCase().trim()));
                    this.tabpane.getSelectionModel().select(0);
                }
                case "PlayList" -> {
                    this.flPlayList.setPredicate(pl -> pl.getName().toLowerCase().contains(newValue.toLowerCase().trim()));
                    this.tabpane.getSelectionModel().select(1);
                }
            }
        });
        this.cb_search.getSelectionModel().selectedItemProperty().addListener((_, _, newVal) -> {
            if (newVal != null) this.tf_search.setText("");
        });
    }

    /**
     * This method is used to stop song if playing
     */
    private void stopSong() {
        if (mp_actual_song != null) {
            mp_actual_song.stop();
        }
    }

    /**
     * This method is used to configure next and prev buttons
     */
    private void configurePrevAndNext() {
        this.btn_prev.setOnAction(_ -> {
            this.stopSong();
            if (this.tabpane.getSelectionModel().isSelected(0)) {
                if (this.table_songs.getItems() != null && this.table_songs.getSelectionModel().getSelectedItem() != null) {
                    this.table_songs.getSelectionModel().selectPrevious();
                    final SongDAO s = new SongDAO(this.table_songs.getSelectionModel().getSelectedItem().getId());
                    this.updateSongValues(s);
                    mp_actual_song.play();
                    this.updateSongLabels(s);
                }
            } else if (this.tabpane.getSelectionModel().isSelected(1)) {
                if (this.table_pl_songs.getItems() != null && this.table_pl_songs.getSelectionModel().getSelectedItem() != null) {
                    this.table_pl_songs.getSelectionModel().selectPrevious();
                    final SongDAO s = new SongDAO(this.table_pl_songs.getSelectionModel().getSelectedItem().getId());
                    this.updateSongValues(s);
                    mp_actual_song.play();
                    this.updateSongLabels(s);
                }
            }

        });
        this.btn_next.setOnAction(_ -> {
            this.stopSong();
            if (this.tabpane.getSelectionModel().isSelected(0)) {
                if (this.table_songs.getItems() != null && this.table_songs.getSelectionModel().getSelectedItem() != null) {
                    this.table_songs.getSelectionModel().selectNext();
                    final SongDAO s = new SongDAO(this.table_songs.getSelectionModel().getSelectedItem().getId());
                    this.updateSongValues(s);
                    mp_actual_song.play();
                    this.updateSongLabels(s);
                }
            } else if (this.tabpane.getSelectionModel().isSelected(1)) {
                if (this.table_pl_songs.getItems() != null && this.table_pl_songs.getSelectionModel().getSelectedItem() != null) {
                    this.table_pl_songs.getSelectionModel().selectNext();
                    final SongDAO s = new SongDAO(this.table_pl_songs.getSelectionModel().getSelectedItem().getId());
                    this.updateSongValues(s);
                    mp_actual_song.play();
                    this.updateSongLabels(s);
                }
            }
        });
    }

    /**
     * This method is used to update Labels of the Song TitledPane
     *
     * @param s song to update the labels
     */
    private void updateSongLabels(final SongDAO s) {
        if (s != null) {
            this.duration_actual_song.setText("Duración : " + Math.round(s.getDuration() / 3600) + "h:" + Math.round((s.getDuration() % 3600) / 60) + "m:" + Math.round(s.getDuration() % 60) + "s");
            this.nrep_actual_song.setText("Número reproducciones: " + s.getNPlays());
            this.genre_actual_song.setText("Género: " + s.getGenre().getName());
        }
    }

    /**
     * This method is used to clear Labels on Disc TitledPane
     */
    private void clearLabelsDisc() {
        this.pub_actual_disc.setText("");
        this.name_actual_disc.setText("");
        this.image_actual_disc.setImage(Tools.default_photo_disc);
    }

    /**
     * This method is used to clear Labels on Song TitledPane
     */
    private void clearLabelsSong() {
        this.duration_actual_song.setText("");
        this.nrep_actual_song.setText("");
        this.genre_actual_song.setText("");
    }

}
