package com.lab.diamond.model;

import java.util.ArrayList;
import java.util.Comparator;

public class DiamondFund {
    private ArrayList<Gem> gems;

    public DiamondFund() {
        gems = new ArrayList<Gem>();
    }

    public void addGem(Gem gem) {
        if (gem != null) {
            gems.add(gem);
        }
    }

    public ArrayList<Gem> getGems() {
        return new ArrayList<Gem>(gems);
    }

    public void setGems(ArrayList<Gem> gems) {
        if (gems == null) {
            this.gems = new ArrayList<Gem>();
        } else {
            this.gems = new ArrayList<Gem>(gems);
        }
    }

    public void sortByValue() {
        Comparator<Gem> comparator = new Comparator<Gem>() {
            @Override
            public int compare(Gem first, Gem second) {
                return Double.compare(first.getValue(), second.getValue());
            }
        };
        gems.sort(comparator);
    }

    public void sortByTransparency() {
        Comparator<Gem> comparator = new Comparator<Gem>() {
            @Override
            public int compare(Gem first, Gem second) {
                int firstTransparency = first.getVisualParameters().getTransparency();
                int secondTransparency = second.getVisualParameters().getTransparency();
                return Integer.compare(firstTransparency, secondTransparency);
            }
        };
        gems.sort(comparator);
    }

    public ArrayList<Gem> findByTransparencyRange(int min, int max) {
        ArrayList<Gem> result = new ArrayList<Gem>();

        if (min > max) {
            return result;
        }

        for (int i = 0; i < gems.size(); i++) {
            Gem gem = gems.get(i);
            int transparency = gem.getVisualParameters().getTransparency();
            if (transparency >= min && transparency <= max) {
                result.add(gem);
            }
        }
        return result;
    }
}