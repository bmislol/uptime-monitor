package com.bmislol.uptime_monitor.endpoint;

public class MonitoredEndpoint{

    // fields for the webpage to be monitored
    private Long id;
    private String url;
    private String name;

    // constructors
    public MonitoredEndpoint() {}
    
    public MonitoredEndpoint(Long id, String url, String name){
        this.id = id;
        this.url = url;
        this.name = name;
    }

    // getters
    public Long getId(){
        return id;
    }
    
    public String getUrl(){
        return url;
    }

    public String getName(){
        return name;
    }

    // setters
    public void setId(Long id){
        this.id = id;
    }

    public void setUrl(String url){
        this.url = url;
    }

    public void setName(String name){
        this.name = name;
    }
}