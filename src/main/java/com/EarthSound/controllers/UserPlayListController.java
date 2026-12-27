package com.EarthSound.controllers;

import com.EarthSound.interfaces.IBeans.IArtist;
import com.EarthSound.interfaces.IBeans.IDisc;
import com.EarthSound.interfaces.IBeans.IPlayList;
import com.EarthSound.interfaces.IBeans.ISong;
import com.EarthSound.models.DAO.SQL.ArtistDAO;
import com.EarthSound.models.DAO.SQL.DiscDAO;
import com.EarthSound.models.DAO.SQL.PlayListDAO;
import com.EarthSound.models.beans.User;
import com.EarthSound.utils.Dialog;
import com.jfoenix.controls.JFXButton;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.List;

public class UserPlayListController {

    private static User actual_user;
    private final List<IPlayList> user_playlist = new ArrayList<>();
    @FXML
    private JFXButton bnt_insert;
    @FXML
    private ComboBox<IArtist> cb_artist;
    @FXML
    private ComboBox<IDisc> cb_disc;
    @FXML
    private ComboBox<IPlayList> cb_playlist;
    @FXML
    private ComboBox<ISong> cb_song;
    @FXML
    private TableView<IPlayList> table_playlist;
    @FXML
    private TableView<ISong> table_songs;
    @FXML
    private TableColumn<IPlayList, String> tc_pl_name, tc_description;
    @FXML
    private TableColumn<ISong, String> tc_song_artist, tc_song_disc, tc_song_name;
    @FXML
    private MenuItem add_pl;

    @FXML
    protected void initialize() {
        this.configureTables();
        this.updateTables();
        this.bindingComboboxes();
        this.addDeleteButtonToTables();
        this.add_pl.setOnAction(_ -> {
            final PlayListDAO pl = new PlayListDAO();
            final String name = Dialog.showDialogString("Creando nueva PlayList", "", "Introduzca el nuevo nombre de la PlayList", "");
            final String description = Dialog.showDialogString("Añadir descripcion", "", "Introduzca una breve descripcion de la PlayList", "");
            if (name != null && description != null) {
                pl.setName(name);
                pl.setDescription(description);
                pl.setCreator(actual_user);
                pl.persist();
            } else {
                Dialog.showInformation("Error", "No se creó la PlayList", "Los campos de nombre y descripción son obligatorios!");
            }
            this.updateTables();
        });
        this.bnt_insert.setOnAction(_ -> {
            if (this.cb_playlist.getSelectionModel().getSelectedItem() != null && this.cb_song.getSelectionModel().getSelectedItem() != null) {
                final PlayListDAO pl = new PlayListDAO(this.cb_playlist.getSelectionModel().getSelectedItem().getId());
                if (pl.addSong(this.cb_song.getSelectionModel().getSelectedItem())) {
                    Dialog.showInformation("¡Éxito!", "La canción " + this.cb_song.getValue().getName() + " se añadió correctamente a la PlayList", this.cb_playlist.getValue().getName());
                } else {
                    Dialog.showWarning("¡!", "La canción " + this.cb_song.getValue().getName() + " no se pudo añadir correctamente a la PlayList", this.cb_playlist.getValue().getName()+"\nRevise que no esté dicha canción ya en la playlist");
                }
                this.updateTables();
            }
        });
    }

    private void updateTables() {
        this.user_playlist.clear();
        for (int i = 0; i < actual_user.getSubPL().size(); i++) {
            if (actual_user.getSubPL().get(i).getCreator().getId() == actual_user.getId()) {
                this.user_playlist.add(actual_user.getSubPL().get(i));
            }
        }
        this.table_playlist.setItems(FXCollections.observableArrayList(this.user_playlist));
        this.cb_playlist.setItems(FXCollections.observableArrayList(this.user_playlist));
        this.table_playlist.refresh();
    }

    private void bindingComboboxes() {
        this.cb_artist.setItems(FXCollections.observableArrayList(ArtistDAO.listAll()));
        this.cb_artist.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                this.cb_disc.setDisable(true);
                final ArtistDAO a = new ArtistDAO(newValue.getId());
                this.cb_disc.setItems(FXCollections.observableArrayList(a.getDiscs()));
                this.cb_disc.setDisable(false);
            }
        });
        this.cb_disc.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                this.cb_song.setDisable(true);
                final DiscDAO d = new DiscDAO(newValue.getId());
                this.cb_song.setItems(FXCollections.observableArrayList(d.getSongs()));
                this.cb_song.setDisable(false);
            }
        });
    }

    private void configureTables() {
        this.tc_pl_name.setCellValueFactory(eachPlayList -> new SimpleStringProperty(eachPlayList.getValue().getName()));
        this.tc_description.setCellValueFactory(eachPlayList -> new SimpleStringProperty(eachPlayList.getValue().getDescription()));
        this.tc_song_artist.setCellValueFactory(eachSong -> new SimpleStringProperty(eachSong.getValue().getDisc().getArtist().getName()));
        this.tc_song_disc.setCellValueFactory(eachSong -> new SimpleStringProperty(eachSong.getValue().getDisc().getName()));
        this.tc_song_name.setCellValueFactory(eachSong -> new SimpleStringProperty(eachSong.getValue().getName()));
        this.table_playlist.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                final PlayListDAO d = new PlayListDAO(this.table_playlist.getSelectionModel().getSelectedItem().getId());
                this.table_songs.setItems(null);
                this.table_songs.setItems(FXCollections.observableArrayList(d.getPlayList()));
            }
        });
        this.tc_pl_name.setCellFactory(_ -> {
            TableCell<IPlayList, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(final String item, final boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                }
            };
            cell.setOnMouseClicked(event -> {
                if (event.getClickCount() > 1) {
                    if (!cell.isEmpty()) {
                        final PlayListDAO pl = new PlayListDAO(this.table_playlist.getSelectionModel().getSelectedItem().getId());
                        final String newName = Dialog.showDialogString("Actualizando nombre de la lista",pl.getName(),"Introduzca un nuevo nombre", pl.getName());
                        if(newName!=null){
                            pl.setName(newName);
                            pl.persist();
                        }else{
                            Dialog.showInformation("No actualizaste el nombre de la lista",pl.getName(),"Seguirá siendo: "+pl.getName());
                        }
                        this.updateTables();
                    }
                }
            });
            return cell;
        });
        this.tc_description.setCellFactory(_ -> {
            TableCell<IPlayList, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(final String item, final boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                }
            };
            cell.setOnMouseClicked(event -> {
                if (event.getClickCount() > 1) {
                    if (!cell.isEmpty()) {
                        final PlayListDAO pl = new PlayListDAO(this.table_playlist.getSelectionModel().getSelectedItem().getId());
                        final String newDescription = Dialog.showDialogString("Actualizando descripción de la lista ", pl.getDescription(),"Introduzca un nuevo nombre", pl.getDescription());
                        if(newDescription!=null){
                            pl.setDescription(newDescription);
                            pl.persist();
                        }else{
                            Dialog.showInformation("No actualizaste la descripción de la lista",pl.getName(),"Seguirá siendo: "+pl.getDescription());
                        }
                        this.updateTables();
                    }
                }
            });
            return cell;
        });
    }

    /**
     * This method is called at the start of the view. It adds a new Column delete on the 2 tables
     */
    private void addDeleteButtonToTables() {
        //Añadimos el botón eliminar a la tabla PlayList
        final TableColumn<IPlayList, Void> colBtnPL = new TableColumn<>("Eliminar");
        colBtnPL.setStyle("-fx-alignment: CENTER;");
        final Callback<TableColumn<IPlayList, Void>, TableCell<IPlayList, Void>> cellFactoryPL = new Callback<>() {
            @Override
            public TableCell<IPlayList, Void> call(final TableColumn<IPlayList, Void> param) {
                return new TableCell<>() {
                    private final JFXButton btn = new JFXButton("Eliminar");
                    @Override
                    public void updateItem(final Void item, final boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            this.setGraphic(null);
                        } else {
                            this.btn.setOnAction(_ -> {
                                final PlayListDAO p = new PlayListDAO(getTableView().getItems().get(getIndex()).getId());
                                p.remove();
                                Dialog.showInformation("¡Éxito!","La PlayList se borró correctamente",p.getName());
                                updateTables();
                            });
                            this.btn.setStyle("-fx-background-color: rgb(241,65,65);");
                            setGraphic(this.btn);
                        }
                    }
                };
            }
        };
        colBtnPL.setCellFactory(cellFactoryPL);
        this.table_playlist.getColumns().add(colBtnPL);
        //------------------------------------------------------------------
        //Añadimos el botón eliminar a una nueva columna en la tabla canción
        final TableColumn<ISong, Void> colBtnS = new TableColumn<>("Eliminar");
        colBtnS.setStyle("-fx-alignment: CENTER;");
        final Callback<TableColumn<ISong, Void>, TableCell<ISong, Void>> cellFactoryS = new Callback<>() {
            @Override
            public TableCell<ISong, Void> call(final TableColumn<ISong, Void> param) {
                return new TableCell<>() {
                    private final JFXButton btn = new JFXButton("Eliminar");

                    @Override
                    public void updateItem(final Void item, final boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            this.setGraphic(null);
                        } else {
                            this.btn.setOnAction(_ -> {
                                final PlayListDAO pl = new PlayListDAO(table_playlist.getSelectionModel().getSelectedItem().getId());
                                pl.removeSong(getTableView().getItems().get(getIndex()));
                                Dialog.showInformation("¡Éxito!", "La canción se borró correctamente: ", getTableView().getItems().get(getIndex()).getName() + " de la PlayList " + pl.getName());
                                updateTables();
                            });
                            this.btn.setStyle("-fx-background-color: rgb(241,65,65);");
                            setGraphic(this.btn);
                        }
                    }
                };
            }
        };
        colBtnS.setCellFactory(cellFactoryS);
        this.table_songs.getColumns().add(colBtnS);
        //-------------------------------------------------------------------------------
    }

    public static void setActual_user(final User u) {
        actual_user = u;
    }
}
