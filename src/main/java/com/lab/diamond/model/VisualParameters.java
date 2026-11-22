package com.lab.diamond.model;

public class VisualParameters {
    private String color;
    private int transparency;
    private int facets;

    public VisualParameters() {
    }

    public VisualParameters(String color, int transparency, int facets) {
        this.color = color;
        this.transparency = transparency;
        this.facets = facets;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getTransparency() {
        return transparency;
    }

    public void setTransparency(int transparency) {
        this.transparency = transparency;
    }

    public int getFacets() {
        return facets;
    }

    public void setFacets(int facets) {
        this.facets = facets;
    }

    @Override
    public String toString() {
        return "VisualParameters{color='" + color + "', transparency=" + transparency
                + ", facets=" + facets + "}";
    }
}