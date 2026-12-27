package com.EarthSound.utils;

import com.EarthSound.interfaces.IBeans.IComment;
import com.EarthSound.interfaces.IBeans.IPlayList;
import com.EarthSound.models.DAO.SQL.CommentDAO;
import com.EarthSound.models.DAO.SQL.UserDAO;
import com.jfoenix.controls.JFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

public final class CommentActionsCell extends TableCell<IComment, String> {
    private final JFXButton btnEdit = createButton("Editar", "rgb(255,154,0)");
    private final JFXButton btnDelete = createButton("Eliminar", "rgb(241,65,65)");
    private final HBox hbox = new HBox(8, btnEdit, btnDelete);

    private final UserDAO actual_user;;
    private final TableView<IPlayList> table_playlist;

    public CommentActionsCell(final UserDAO actual_user, final TableView<IPlayList> table_playlist) {
        this.table_playlist = table_playlist;
        this.actual_user = actual_user;
        hbox.setAlignment(Pos.CENTER);
    }

    @Override
    protected void updateItem(final String item, final boolean empty) {
        super.updateItem(item, empty);
        final IComment comment = (empty || getTableRow() == null) ? null : getTableRow().getItem();
        if (comment == null) {
            setGraphic(null);
            return;
        }

        final long userId = actual_user.getId();
        final boolean isAuthor = comment.getUser().getId() == userId;
        final IPlayList selectedPlaylist = table_playlist.getSelectionModel().getSelectedItem();
        final boolean isCreator = selectedPlaylist != null && selectedPlaylist.getCreator().getId() == userId;

        if (!isAuthor && !isCreator) {
            setGraphic(null);
            return;
        }

        btnEdit.setVisible(isAuthor);
        btnEdit.setManaged(isAuthor);
        btnEdit.setOnAction(_ -> editComment(comment, getTableView()));
        btnDelete.setOnAction(_ -> deleteComment(comment, getTableView()));
        setGraphic(hbox);
    }

    private void editComment(final IComment comment, final TableView<IComment> table_comments) {
        final CommentDAO dao = new CommentDAO(comment.getId());
        final String newText = Dialog.showDialogString("Editar comentario", "Introduce el nuevo comentario", "Comentario:", dao.getComment());
        if (newText != null && !newText.trim().isEmpty()) {
            dao.setComment(newText);
            dao.persist();
            reloadComments(dao.getPlayList(), table_comments);
        }
    }

    private void deleteComment(final IComment comment, final TableView<IComment> table_comments) {
        final CommentDAO dao = new CommentDAO(comment.getId());
        final IPlayList playlist = dao.getPlayList();
        if (Dialog.showConfirmation("Eliminar comentario", "¿Estás seguro de eliminar este comentario?", "Comentario: " + dao.getComment())) {
            dao.remove();
            reloadComments(playlist, table_comments);
        }
    }

    private void reloadComments(final IPlayList playlist, final TableView<IComment> table_comments) {
        if (playlist != null) {
            table_comments.setItems(FXCollections.observableArrayList(playlist.getComments()));
        }
    }

    private static JFXButton createButton(final String text, final String rgb) {
        final JFXButton btn = new JFXButton(text);
        btn.setStyle("-fx-background-color: " + rgb + ";");
        return btn;
    }
}
