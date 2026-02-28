package services;

import java.sql.SQLException;
import java.util.List;

public interface IserviceForum<T> {

    void ajouterForumPost(T t) throws SQLException;
    void modifierForumPost(T t) throws SQLException;
    void supprimerForumPost(int id) throws SQLException;

    List<T> afficherForumPosts() throws SQLException;
    T getById(int id) throws SQLException;
}