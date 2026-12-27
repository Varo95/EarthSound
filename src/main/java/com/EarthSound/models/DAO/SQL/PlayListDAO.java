package com.EarthSound.models.DAO.SQL;

import com.EarthSound.interfaces.IBeans.IUser;
import com.EarthSound.interfaces.IBeans.IComment;
import com.EarthSound.interfaces.IBeans.ISong;
import com.EarthSound.interfaces.IDAO.IPlayListDAO;
import com.EarthSound.models.beans.PlayList;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PlayListDAO extends PlayList implements IPlayListDAO {

    private static final Logger logger = LoggerFactory.getLogger(PlayListDAO.class);

    private enum querys {
        SELECT_ALL("SELECT playlist.id as id,name,description,id_ucreator, (SELECT count(id_user) from subscribe WHERE playlist.id=subscribe.id_playlist) as nsubs FROM playlist"),
        SELECT_BY_ID("SELECT playlist.id as id,name,description,id_ucreator, (SELECT count(id_user) FROM subscribe WHERE id_playlist=?) as nsubs FROM playlist WHERE playlist.id=?"),
        INSERT("INSERT INTO playlist(name,description,id_ucreator) VALUES(?,?,?)"),
        UPDATE_BY_ID("UPDATE playlist SET name=?,description=?,id_ucreator=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM playlist WHERE id=?"),

        GETNSUBS("SELECT COUNT(id_user) as nsub from subscribe WHERE id_playlist=?"),
        GETSONGS("SELECT id_song from pl_songs WHERE id_playlist=?"),
        GETCOMMENTS("SELECT id from comment WHERE id_playlist=?"),
        GETSUBS("SELECT id_user from subscribe WHERE id_playlist=?"),

        ADDSONGPL("INSERT INTO pl_songs(id_playlist,id_song) VALUES(?,?)"),
        DELETESONGPL("DELETE FROM pl_songs WHERE id_playlist=? AND id_song=?");
        private final String q;

        querys(String q) {
            this.q = q;
        }

        public String getQ() {
            return this.q;
        }
    }

    public PlayListDAO() {
        super();
    }

    public PlayListDAO(final long id) {
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id, id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    PlayList p = instanceBuilder(rs);
                    setId(p.getId());
                    setName(p.getName());
                    setDescription(p.getDescription());
                    setCreator(p.getCreator());
                }
                rs.close();
            } catch (final SQLException e) {
                logger.error("Hubo un problema con la conexión en la base de datos a la hora de instanciar la playlistcon el id: {}\n con el mensaje:\n {}", id, e.getMessage());
            }
        }
    }

    @Override
    public void persist() {
        final List<Object> params = new ArrayList<>(List.of(getName(), getDescription(), getCreator().getId()));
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
            logger.error("No se pudo eliminar la playlist con el id:{}", getId());
        }
    }

    @Override
    public long getNSubs() {
        long result = super.getNSubs();
        final ResultSet rs = SQL.execQuery(querys.GETNSUBS.getQ(), List.of(getId()));
        if (rs != null) {
            try {
                while (rs.next()) {
                    result = rs.getLong("nsub");
                }
                rs.close();
            } catch (final SQLException e) {
                logger.error("Hubo un error al intentar replegar el numero de suscriptores de la playlist {}:\n{}", getName(), e.getMessage());
            }
        }
        return result;
    }

    @Override
    public List<IUser> getSubs() {
        final List<IUser> result = super.getSubs();
        final ResultSet rs = SQL.execQuery(querys.GETSUBS.getQ(), List.of(getId()));
        if(rs != null){
            result.clear();
            try{
                while(rs.next()){
                    result.add(new UserDAO(rs.getLong("id_user")));
                }
                rs.close();
            }catch (final SQLException e){
                logger.error("Hubo un error al intentar replegar la lista de suscriptores de la playlist {}:\n{}", getName(), e.getMessage());
            }
        }
        return result;
    }

    @Override
    public List<ISong> getPlayList() {
        final List<ISong> result = super.getPlayList();
        try {
            final ResultSet rs = SQL.execQuery(querys.GETSONGS.getQ(), List.of(getId()));
            if (rs != null) {
                result.clear();
                while (rs.next()) {
                    final SongDAO s = new SongDAO(rs.getLong("id_song"));
                    result.add(s);
                }
                super.setPlayList(result);
                rs.close();
            }
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al replegar las canciones de la playlist:{}\nCon el mensaje:\n{}", getName(), e.getMessage());
        }
        return result;
    }

    @Override
    public List<IComment> getComments() {
        final List<IComment> result = super.getComments();
        try {
            final ResultSet rs = SQL.execQuery(querys.GETCOMMENTS.getQ(), List.of(getId()));
            if (rs != null) {
                result.clear();
                while (rs.next()) {
                    final CommentDAO c = new CommentDAO(rs.getLong("id"));
                    c.setPlayList(this);
                    result.add(c);
                }
                super.setComments(result);
                rs.close();
            }
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al replegar los comentarios de la playlist: {}\nCon el mensaje:\n{}", getName(), e.getMessage());
        }
        return result;
    }

    @Override
    public boolean addSong(final ISong song) {
        final long id = SQL.execUpdate(querys.ADDSONGPL.getQ(), List.of(getId(), song.getId()), true);
        return id != -1;
    }

    @Override
    public boolean removeSong(final ISong song) {
        final long id = SQL.execUpdate(querys.DELETESONGPL.getQ(), List.of(getId(), song.getId()), false);
        return id != -1;
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------
    public static PlayList instanceBuilder(final ResultSet rs) {
        final PlayList result = new PlayList();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setName(rs.getString("name"));
                result.setDescription(rs.getString("description"));
                result.setCreator(new UserDAO(rs.getLong("id_ucreator")));
                result.setNSubs(rs.getLong("nsubs"));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar un PlayList con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }

    public static List<PlayList> listAll(){
        final List<PlayList> list = new CopyOnWriteArrayList<>();
        try {
            final ResultSet rs = SQL.execQuery(querys.SELECT_ALL.getQ(), null);
            while (rs.next()) {
                list.add(instanceBuilder(rs));
            }
            rs.close();
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al cargar la lista de PlayList:\nCon el mensaje:\n{}", e.getMessage());
        }
        return list;
    }
}
