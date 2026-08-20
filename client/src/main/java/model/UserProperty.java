package model;

import javafx.beans.property.Property;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;


public class UserProperty  {
    private SimpleStringProperty username = new SimpleStringProperty();
//    private SimpleStringProperty password = new SimpleStringProperty();
    private SimpleStringProperty email = new SimpleStringProperty();

    public UserProperty(String username, /*String password,*/ String email) {
        this.username.set(username);
//        this.password.set(password);
        this.email.set(email);
    }

    public String getUsername() {
        return username.get();
    }

    public SimpleStringProperty usernameProperty() {
        return username;
    }

    public void setUsername(String username) {
        this.username.set(username);
    }

//    public String getPassword() {
//        return password.get();
//    }
//
//    public SimpleStringProperty passwordProperty() {
//        return password;
//    }
//
//    public void setPassword(String password) {
//        this.password.set(password);
//    }

    public String getEmail() {
        return email.get();
    }

    public SimpleStringProperty emailProperty() {
        return email;
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public User ToUser(){
        return new User(username.getValue(), /*password.getValue(),*/ email.getValue());
    }
}
