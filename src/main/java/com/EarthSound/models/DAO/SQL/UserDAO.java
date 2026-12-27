package com.EarthSound.models.DAO.SQL;

import com.EarthSound.interfaces.IBeans.IUser;
import com.EarthSound.interfaces.IBeans.IPlayList;
import com.EarthSound.interfaces.IDAO.IUserDAO;
import com.EarthSound.models.beans.User;
import com.EarthSound.utils.Tools;
import com.EarthSound.utils.connections.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO extends User implements IUserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    private enum querys {
        SELECT_ALL("SELECT id,name,passwd,photoURL,disabled FROM _user"),
        SELECT_BY_ID("SELECT id,name,passwd,photoURL,disabled FROM _user WHERE id=?"),
        SELECT_BY_NAME("SELECT id,passwd,photoURL,disabled FROM _user WHERE name=?"),
        INSERT("INSERT INTO _user(name,passwd,photoURL,disabled) VALUES(?,?,?,?)"),
        UPDATE_BY_ID("UPDATE _user SET name=?,passwd=?,photoURL=?,disabled=? WHERE id=?"),
        DELETE_BY_ID("DELETE FROM _user WHERE id=?"),
        DISABLE_USER_BYID("UPDATE _user SET disabled=? WHERE id=?"),

        GETPASSWORD_BY_ID("SELECT passwd FROM _user WHERE id=?"),
        GETPASSWORD_BY_NAME("SELECT id,passwd FROM _user WHERE name LIKE ?"),
        SUBSCRIBE("INSERT INTO subscribe(id_user, id_playlist) VALUES(?,?)"),
        UNSUBSCRIBE("DELETE FROM subscribe WHERE id_playlist=? AND id_user=?"),

        GETMYPL("SELECT id,name,description FROM playlist WHERE id_ucreator=? "),
        GETSUBSPL("SELECT playlist.id as id,name,description,id_ucreator FROM playlist, subscribe WHERE subscribe.id_playlist=playlist.id AND subscribe.id_user=?");
        private final String q;

        querys(final String q) {
            this.q = q;
        }

        public String getQ() {
            return this.q;
        }
    }

    public UserDAO(){
        super();
    }

    public UserDAO(final long id) {
        super();
        final ResultSet rs = SQL.execQuery(querys.SELECT_BY_ID.getQ(), List.of(id));
        if (rs != null) {
            try {
                while (rs.next()) {
                    final User u = instanceBuilder(rs);
                    setId(u.getId());
                    setName(u.getName());
                    setPassword(u.getPassword());
                    setPhoto(u.getPhoto());
                    setDisabled(u.isDisabled());
                }
                rs.close();
            } catch (final SQLException e) {
                logger.error("Hubo un error en la conexión a la base de datos al instanciar el UserDAO con el id: {}\nCon el mensaje:\n{}", id, e.getMessage());
            }
        }
    }

    @Override
    public List<IPlayList> getSubPL() {
        final List<IPlayList> result = super.getSubPL();
        try {
            for(final querys q : List.of(querys.GETMYPL, querys.GETSUBSPL)){
                final ResultSet rs = SQL.execQuery(q.getQ(), List.of(getId()));
                if (rs != null) {
                    if(q == querys.GETMYPL){
                        result.clear();
                    }
                    while (rs.next()) {
                        final PlayListDAO pl = new PlayListDAO(rs.getLong("id"));
                        pl.setCreator(q == querys.GETMYPL ? this : new UserDAO(rs.getLong("id_ucreator")));
                        result.add(pl);
                    }
                    rs.close();
                }
            }
            super.setSubPL(result);
        } catch (final SQLException e) {
            logger.error("Hubo un error en la conexión a la base de datos al replegar las playlists del usuario:{}\nCon el mensaje:\n{}", getName(), e.getMessage());
        }
        return result;
    }

    @Override
    public void setDisabled(final boolean disabled) {
        final long id = SQL.execUpdate(querys.DISABLE_USER_BYID.getQ(), List.of(disabled, getId()), false);
        if (id == -1) {
            logger.error("Hubo un error al intentar desactivar el usuario");
        }
    }

    @Override
    public boolean subscribe(final IPlayList pl){
        final long id = SQL.execUpdate(querys.SUBSCRIBE.getQ(), List.of(getId(), pl.getId()),true);
        return id != -1;
    }

    @Override
    public boolean unSubscribe(final IPlayList pl){
        final long id = SQL.execUpdate(querys.UNSUBSCRIBE.getQ(), List.of(pl.getId(), getId()), false);
        return id != -1;
    }

    @Override
    public void persist() {
        final List<Object> params = new ArrayList<>(List.of(getName(), Tools.encryptMD5(getPassword()), getPhoto(), isDisabled()));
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
            logger.error("Hubo un error al intentar eliminar el usuario con nombre: {}.{}", getId(), getName());
        }
    }

//------------------------------------------------------Utilidades------------------------------------------------------
//----------------------------------------------------------------------------------------------------------------------

    public static User instanceBuilder(final ResultSet rs) {
        final User result = new User();
        if (rs != null) {
            try {
                result.setId(rs.getLong("id"));
                result.setName(rs.getString("name"));
                result.setPassword(rs.getString("passwd"));
                result.setPhoto(rs.getString("photoURL"));
                result.setDisabled(rs.getBoolean("disabled"));
            } catch (final SQLException e) {
                logger.error("Hubo un error al instanciar un Usuario con el instancebuilder en:\n{}", e.getMessage());
            }
        }
        return result;
    }

    /**
     * This method is used to verify the integrity of user
     * @param userToCheck the user that needs to verify is password
     * @return true if registered and hashpassword matches, false if not registered or not matches
     */
    public static boolean checkUser(final IUser userToCheck) {
        final boolean hasId = userToCheck.getId() != -1;
        final querys query = hasId ? querys.GETPASSWORD_BY_ID : querys.GETPASSWORD_BY_NAME;
        final Object param = hasId ? userToCheck.getId() : userToCheck.getName();
        final String criteria = hasId ? "el id" : "el nombre";

        String encryptedDBPwd = "";

        try (final ResultSet rs = SQL.execQuery(query.getQ(), List.of(param))) {
            if (rs != null) {
                while (rs.next()) {
                    encryptedDBPwd = rs.getString("passwd");
                    if (!hasId) {
                        userToCheck.setId(rs.getLong("id"));
                    }
                }
            }
        } catch (final SQLException e) {
            logger.error("Hubo un error al intentar recuperar la contraseña del usuario por {}. Con el mensaje:\n{}", criteria, e.getMessage());
        }
        return !encryptedDBPwd.isEmpty() && Tools.encryptMD5(userToCheck.getPassword()).equals(encryptedDBPwd);
    }

}
