package com.lab.diamond.model;

public class Gem {
    private String id;
    private String name;
    private String preciousness;
    private String origin;
    private VisualParameters visualParameters;
    private double value;

    public Gem() {
        visualParameters = new VisualParameters();
    }

    public Gem(String id, String name, String preciousness, String origin,
               VisualParameters visualParameters, double value) {
        this.id = id;
        this.name = name;
        this.preciousness = preciousness;
        this.origin = origin;
        this.visualParameters = visualParameters;
        this.value = value;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPreciousness() {
        return preciousness;
    }

    public void setPreciousness(String preciousness) {
        this.preciousness = preciousness;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public VisualParameters getVisualParameters() {
        return visualParameters;
    }

    public void setVisualParameters(VisualParameters visualParameters) {
        this.visualParameters = visualParameters;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "Gem{id='" + id + "', name='" + name + "', preciousness='" + preciousness
                + "', origin='" + origin + "', visualParameters=" + visualParameters
                + ", value=" + value + "}";
    }
}