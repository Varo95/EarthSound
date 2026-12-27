package com.EarthSound.models.DAO.SQL;

import com.EarthSound.interfaces.IDAO.ISongDAO;
import com.EarthSound.models.beans.Song;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongDAO extends Song implements ISongDAO {

    private static final Logger logger = LoggerFactory.getLogger(SongDAO.class);

    private enum querys {
        SELECT_ALL("SELECT id,name,duration,songURL,id_genre,n_plays,id_disc FROM song"),
        SELECT_BY_ID("SELECT id,name,duration,songURL,id_genre,n_plays,id_disc FROM song WHERE id=?"),
        GETDISC("SELECT id,name,photourl,fecha from disco WHERE id=?"),
        INSERT("INSERT INTO song(name,duration,songURL,id_genre,n_plays,id_disc) VALUES(?,?,?,?,?,?)"),
        UPDATE_BY_ID("UPDATE song SET name=?,duration=?,songURL=?,id_genre=?,n_plays=?,id_disc=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM song WHERE id=?"),
        ADDNPLAY("UPDATE song SET n_plays=? WHERE id=?");
        private final String q;
        querys(final String q) {
            this.q = q;
        }
        public String getQ() {
            return this.q;
        }
    }

    public SongDAO(){
        super();
    }

    public SongDAO(final long id){
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    final Song s = instanceBuilder(rs);
                    setId(s.getId());
                    setName(s.getName());
                    setDuration(s.getDuration());
                    setSongURL(s.getSongURL());
                    setGenre(s.getGenre());
                    super.setNPlays(s.getNPlays());
                    setDisc(s.getDisc());
                }
                rs.close();
            }catch (final SQLException e){
                logger.error("Hubo un error en la conexión a la base de datos al instanciar el SongDAO con el id: {}\nCon el mensaje:\n{}", id, e.getMessage());
            }
        }
    }

    @Override
    public void persist() {
        List<Object> params = new ArrayList<>(List.of(getName(), getDuration(), getSongURL(), getGenre().getId(), getNPlays(), getDisc().getId()));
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
        if(rs == -1){
            logger.error("No se pudo eliminar la canción con el id:{}", getId());
        }
    }

    @Override
    public void setNPlays(final long nPlays) {
        if(getId() != -1) {
            final long rs = SQL.execUpdate(querys.ADDNPLAY.getQ(), List.of(nPlays, getId()), false);
            if(rs == -1){
                logger.error("No se pudo actualizar el número de plays de la canción: {}.{}", getId(), getName());
            }
        }
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------
    public static Song instanceBuilder(final ResultSet rs){
        final Song result = new Song();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setName(rs.getString("name"));
                result.setDuration(rs.getDouble("duration"));
                result.setSongURL(rs.getString("songURL"));
                result.setGenre(new GenreDAO(rs.getLong("id_genre")));
                result.setNPlays(rs.getLong("n_plays"));
                result.setDisc(new DiscDAO(rs.getLong("id_disc")));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar una Canción con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }
}
