package com.EarthSound.interfaces;

import com.EarthSound.interfaces.IBeans.ISong;
import com.EarthSound.interfaces.IBeans.IPlayList;

public interface IDAO {
    void persist();
    void remove();

    interface IArtistDAO extends IDAO {}
    interface ICommentDAO extends IDAO {}
    interface IDiscDAO extends IDAO {}
    interface IGenreDAO extends IDAO {}
    interface ISongDAO extends IDAO {}

    interface IPlayListDAO extends IDAO {
        boolean addSong(ISong song);
        boolean removeSong(ISong song);
    }

    interface IUserDAO extends IDAO {
        boolean subscribe(IPlayList pl);
        boolean unSubscribe(IPlayList pl);
    }
}

