package com.example.gocarousel.data.model;

public class CarouselItem {
    private final String url;
    private final long version;
    private final String path;

    public CarouselItem(String url, long version, String path) {
        this.url = url;
        this.version = version;
        this.path = path;
    }

    public String getUrl() { return url; }
    public long getVersion() { return version; }
    public String getPath() { return path; }
}
