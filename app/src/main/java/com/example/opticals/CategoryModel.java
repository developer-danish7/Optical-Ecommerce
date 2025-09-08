package com.example.opticals;

public class CategoryModel {
    private String name;
    private int iconResId;

    private String subTitle;

    public CategoryModel(String name, int iconResId, String subTitle) {
        this.name = name;
        this.iconResId = iconResId;
        this.subTitle = subTitle;
    }

    public String getName() {
        return name;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getSubTitle(){
        return subTitle;
    }
}
