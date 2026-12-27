package com.EarthSound.models.DAO.SQL;

import com.EarthSound.interfaces.IBeans.ISong;
import com.EarthSound.interfaces.IDAO.IDiscDAO;
import com.EarthSound.models.beans.Disc;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiscDAO extends Disc implements IDiscDAO {

    private static final Logger logger = LoggerFactory.getLogger(DiscDAO.class);

    private enum querys {
        SELECT_ALL("SELECT id,name,photoURL,pub_date FROM disc"),
        SELECT_BY_ID("SELECT id,name,photoURL,pub_date,id_artist FROM disc WHERE id=?"),
        INSERT("INSERT INTO disc(name,photoURL,pub_date,id_artist) VALUES(?,?,?,?)"),
        UPDATE_BY_ID("UPDATE disc SET name=?,photoURL=?,pub_date=?, id_artist=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM disc WHERE id=?"),

        GETSONGS("SELECT id FROM song WHERE id_disc=? ");
        private final String q;

        querys(String q) {
            this.q = q;
        }

        public String getQ() {
            return this.q;
        }
    }

    public DiscDAO(){
        super();
    }

    public DiscDAO(final long id) {
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    final Disc d = instanceBuilder(rs);
                    setId(d.getId());
                    setName(d.getName());
                    setPhoto(d.getPhoto());
                    setPublicationDate(d.getPublicationDate());
                    setArtist(d.getArtist());
                }
                rs.close();
            } catch (final SQLException e) {
                logger.error("Hubo un error en la conexión a la base de datos al instanciar el DiscDAO con el id: {}\nCon el mensaje:\n{}", id, e.getMessage());
            }
        }
    }

    @Override
    public List<ISong> getSongs() {
        final List<ISong> result = super.getSongs();
        try {
            final ResultSet rs = SQL.execQuery(querys.GETSONGS.getQ(), List.of(getId()));
            if (rs != null) {
                result.clear();
                while (rs.next()) {
                    final SongDAO s = new SongDAO(rs.getLong("id"));
                    s.setDisc(this);
                    result.add(s);
                }
                super.setSongs(result);
                rs.close();
            }
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al replegar las canciones del disco: {}\nCon el mensaje:\n{}", getName(), e.getMessage());
        }
        return result;
    }

    @Override
    public void setSongs(final List<ISong> songs) {
        super.setSongs(songs);
    }

    @Override
    public void persist() {
        final List<Object> params = new ArrayList<>(List.of(getName(), getPhoto(), getPublicationDate(), getArtist().getId()));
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
            logger.error("Hubo un error al intentar eliminar el disco con el id: {}", getId());
        }
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------
    public static Disc instanceBuilder(final ResultSet rs) {
        final Disc result = new Disc();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setName(rs.getString("name"));
                result.setPhoto(rs.getString("photoURL"));
                result.setPublicationDate(rs.getDate("pub_date").toLocalDate());
                result.setArtist(new ArtistDAO(rs.getLong("id_artist")));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar un Disco con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }
}
