package com.EarthSound.models.DAO.SQL;

import com.EarthSound.interfaces.IBeans.IDisc;
import com.EarthSound.interfaces.IDAO.IArtistDAO;
import com.EarthSound.models.beans.Artist;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ArtistDAO extends Artist implements IArtistDAO {

    private static final Logger logger = LoggerFactory.getLogger(ArtistDAO.class);

    private enum querys {
        SELECT_ALL("SELECT id,name,nationality,photoURL FROM artist"),
        SELECT_BY_ID("SELECT id,name,nationality,photoURL FROM artist WHERE id=?"),
        INSERT("INSERT INTO artist(name,nationality,photoURL) VALUES(?,?,?)"),
        UPDATE_BY_ID("UPDATE artist SET name=?,nationality=?,photoURL=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM artist WHERE id=?"),

        GETDISCS("SELECT id FROM disc WHERE id_artist=? ");
        private final String q;

        querys(final String q) {
            this.q = q;
        }

        public String getQ() {
            return this.q;
        }
    }

    public ArtistDAO() {
        super();
    }

    public ArtistDAO(final long id) {
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    final Artist a = instanceBuilder(rs);
                    setId(a.getId());
                    setName(a.getName());
                    setNationality(a.getNationality());
                    setPhoto(a.getPhoto());
                }
                rs.close();
            } catch (final SQLException e) {
                logger.error("Hubo un error en la conexión a la base de datos al instanciar el ArtistaDAO con el id: {}\nCon el mensaje:\n{}", id, e.getMessage());
            }
        }
    }

    @Override
    public List<IDisc> getDiscs() {
        final List<IDisc> result = super.getDiscs();
        final List<Object> params = new ArrayList<>(List.of(getId()));
        try {
            final ResultSet rs = SQL.execQuery(querys.GETDISCS.getQ(), params);
            if (rs != null) {
                result.clear();
                while (rs.next()) {
                    final DiscDAO w = new DiscDAO(rs.getLong("id"));
                    w.setArtist(this);
                    result.add(w);
                }
                super.setDiscs(result);
                rs.close();
            }
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al replegar los discos del artista:{}\nCon el mensaje:\n{}", getName(), e.getMessage());
        }
        return result;
    }

    @Override
    public void setDiscs(final List<IDisc> discs) {
        super.setDiscs(discs);
    }

    @Override
    public void persist() {
        final List<Object> params = new ArrayList<>(List.of(getName(), getNationality(), getPhoto()));
        final querys q = (getId() == -1) ? querys.INSERT : querys.UPDATE_BY_ID;
        if(getId() != -1){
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
            logger.error("Hubo un error al intentar eliminar el artista con el id: {}", getId());
        }
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------
    public static Artist instanceBuilder(final ResultSet rs) {
        final Artist result = new Artist();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setName(rs.getString("name"));
                result.setNationality(rs.getString("nationality"));
                result.setPhoto(rs.getString("photoURL"));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar un Artista con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }

    public static List<Artist> listAll() {
        final List<Artist> list = new CopyOnWriteArrayList<>();
        try {
            final ResultSet rs = SQL.execQuery(querys.SELECT_ALL.getQ(), null);
            while (rs.next()) {
                list.add(instanceBuilder(rs));
            }
            rs.close();
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al cargar la lista de Artistas:\nCon el mensaje:\n{}", e.getMessage());
        }
        return list;
    }

}
