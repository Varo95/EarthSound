package com.EarthSound.utils;

import com.EarthSound.interfaces.IBeans.IPlayList;
import com.EarthSound.interfaces.IBeans.IUser;
import com.EarthSound.models.DAO.SQL.PlayListDAO;
import com.EarthSound.models.DAO.SQL.UserDAO;
import com.jfoenix.controls.JFXButton;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class SubscriptionCell extends TableCell<IPlayList, String> {

    private static final Logger logger = LoggerFactory.getLogger(SubscriptionCell.class);
    private final JFXButton btn = new JFXButton();

    private final UserDAO actual_user;

    public SubscriptionCell(final UserDAO actual_user) {
        this.actual_user = actual_user;
    }

    @Override
    protected void updateItem(final String item, final boolean empty) {
        super.updateItem(item, empty);
        final IPlayList playlist = (empty || getTableRow() == null) ? null : getTableRow().getItem();
        if (playlist == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        if (playlist.getCreator().getId() == actual_user.getId()) {
            setGraphic(null);
            setText("¡Eres el creador!");
            return;
        }

        setText(null);
        // Ideal: resolver esto en el modelo o caché antes de pintar la celda
        final PlayListDAO pl = new PlayListDAO(playlist.getId());
        final List<IUser> subs = pl.getSubs();
        final boolean isSub = subs != null && subs.contains(actual_user);

        configureSubButton(pl, isSub);
        setGraphic(btn);
    }

    private void configureSubButton(final PlayListDAO pl, final boolean isSub) {
        btn.setText(isSub ? "❎" : "✅");
        btn.setStyle(isSub ? "-fx-background-color: rgb(241,65,65);" : "-fx-background-color: rgb(132,227,70);");
        btn.setOnAction(_ -> {
            final boolean ok = isSub ? actual_user.unSubscribe(pl) : actual_user.subscribe(pl);
            if (ok) {
                Dialog.showInformation(
                        "¡Éxito!",
                        isSub ? "Has cancelado tu suscripcion" : "Te has suscrito",
                        (isSub ? "Dejaste de seguir la lista: " : "Ahora sigues la lista: ") + pl.getName()
                );
            }
            reloadPlaylistsAsync(getTableView());
        });
    }

    private void reloadPlaylistsAsync(final TableView<IPlayList> table_playlist) {
        final IPlayList selected = table_playlist.getSelectionModel().getSelectedItem();
        final Long selectedId = selected != null ? selected.getId() : null;

        final Task<List<? extends IPlayList>> task = new Task<>() {
            @Override
            protected List<? extends IPlayList> call() {
                return PlayListDAO.listAll();
            }
        };

        task.setOnSucceeded(_ -> {
            final ObservableList<IPlayList> items = FXCollections.observableArrayList(task.getValue());
            table_playlist.setItems(items);

            // Opcional: restaurar la selección previa si sigue existiendo
            if (selectedId != null) {
                items.stream()
                        .filter(pl -> pl.getId() == selectedId)
                        .findFirst()
                        .ifPresent(table_playlist.getSelectionModel()::select);
            }
        });

        task.setOnFailed(_ -> {
            final Throwable ex = task.getException();
            logger.error("Error al recargar las playlists", ex);
            Dialog.showError("Error", "No se pudieron recargar las listas", "Inténtalo de nuevo más tarde.");
        });

        final Thread thread = new Thread(task, "reload-playlists-thread");
        thread.setDaemon(true);
        thread.start();
    }

}
