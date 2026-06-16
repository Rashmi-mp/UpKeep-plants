package com.example.upkeepplants;

public class Model {
    String data;
    public Model(){
    }
    public Model(String data){
        this.data = data;
    }
    public String getData(){
        return data;
    }
    public void setData(String data){
        this.data = data;
    }
}
