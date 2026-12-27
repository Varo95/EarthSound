package com.EarthSound.models.DAO.SQL;


import com.EarthSound.interfaces.IDAO.ICommentDAO;
import com.EarthSound.models.beans.Comment;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO extends Comment implements ICommentDAO {

    private static final Logger logger = LoggerFactory.getLogger(CommentDAO.class);

    private enum querys {
        SELECT_ALL("SELECT id,date,text,id_user,id_playlist FROM comment"),
        SELECT_BY_ID("SELECT id,date,text,id_user,id_playlist FROM comment WHERE id=?"),
        INSERT("INSERT INTO comment(text,id_user,id_playlist) VALUES(?,?,?)"),
        UPDATE_BY_ID("UPDATE comment SET text=?,id_user=?,id_playlist=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM comment WHERE id=?");
        private final String q;
        querys(final String q) {
            this.q = q;
        }
        public String getQ() {
            return this.q;
        }
    }
    public CommentDAO(){
        super();
    }

    public CommentDAO(final long id){
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    final Comment c = instanceBuilder(rs);
                    setId(c.getId());
                    setTime(c.getTime());
                    setComment(c.getComment());
                    setUser(c.getUser());
                }
                rs.close();
            }catch (final SQLException e){
                logger.error("Hubo un error en la conexión a la base de datos al instanciar el CommentDAO con el id: {}\nCon el mensaje:\n{}", id, e.getMessage());
            }
        }
    }

    @Override
    public void persist() {
        final List<Object> params = new ArrayList<>(List.of(getComment(), getUser().getId(), getPlayList().getId()));
        final querys q = (getId() == -1) ? querys.INSERT : querys.UPDATE_BY_ID;
        if(getId() != -1){
            params.add(getId());
        }
        long rs = SQL.execUpdate(q.getQ(), params, (q == querys.INSERT));
        if (q == querys.INSERT) {
            this.setId(rs);
        }
    }

    @Override
    public void remove() {
        final long rs = SQL.execUpdate(querys.DELETE_BY_ID.getQ(), List.of(getId()), false);
        if(rs == -1){
            logger.error("Hubo un error al intentar eliminar el comentario con el id: {}", getId());
        }
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------
    public static Comment instanceBuilder(final ResultSet rs){
        final Comment result = new Comment();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setTime(rs.getTimestamp("date").toLocalDateTime());
                result.setComment(rs.getString("text"));
                result.setUser(new UserDAO(rs.getLong("id_user")));
                result.setPlayList(new PlayListDAO(rs.getLong("id_playlist")));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar un Comentario con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }
}
