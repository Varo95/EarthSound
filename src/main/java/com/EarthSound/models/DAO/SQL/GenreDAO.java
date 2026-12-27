package com.EarthSound.models.DAO.SQL;

import com.EarthSound.interfaces.IDAO.IGenreDAO;
import com.EarthSound.models.beans.Genre;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GenreDAO extends Genre implements IGenreDAO {

    private static final Logger logger = LoggerFactory.getLogger(GenreDAO.class);

    private enum querys {
        SELECT_ALL("SELECT id,name FROM genre"),
        SELECT_BY_ID("SELECT id,name FROM genre WHERE id=?"),
        INSERT("INSERT INTO genre(name) VALUES(?)"),
        UPDATE_BY_ID("UPDATE genre SET name=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM genre WHERE id=?");
        private final String q;

        querys(final String q) {
            this.q = q;
        }

        public String getQ() {
            return this.q;
        }
    }

    public GenreDAO() {
        super();
    }

    public GenreDAO(final long id) {
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    final Genre g = instanceBuilder(rs);
                    setId(g.getId());
                    setName(g.getName());
                }
                rs.close();
            } catch (final SQLException e) {
                logger.error("Hubo un error en la conexión a la base de datos al instanciar el GenreDAO con el id: {}\nCon el mensaje:\n{}", id, e.getMessage());
            }
        }
    }

    @Override
    public void persist() {
        final List<Object> params = new ArrayList<>(List.of(getName()));
        final querys q = (getId() == -1) ? querys.INSERT : querys.UPDATE_BY_ID;
        if (getId() != -1) {
            params.add(getId());
        }
        final long rs = SQL.execUpdate(q.getQ(), params, (q == querys.INSERT));
        if (q == querys.INSERT) {
            this.setId(rs);
        }
    }

    @Override
    public void remove() {
        final long rs = SQL.execUpdate(querys.DELETE_BY_ID.getQ(), List.of(getId()), false);
        if (rs == -1) {
            logger.error("Hubo un error al intentar eliminar el genero con el id: {}", getId());
        }
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------
    public static Genre instanceBuilder(final ResultSet rs) {
        final Genre result = new Genre();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setName(rs.getString("name"));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar un Genero con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }

    public static List<Genre> listAll() {
        final List<Genre> list = new CopyOnWriteArrayList<>();
        try {
            final ResultSet rs = SQL.execQuery(querys.SELECT_ALL.getQ(), null);
            while (rs.next()) {
                list.add(instanceBuilder(rs));
            }
            rs.close();
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al cargar la lista de Generos:\nCon el mensaje:\n{}", e.getMessage());
        }
        return list;
    }

}