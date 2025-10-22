package com.zpwj.fungames.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Games {
    private int id;
    private String title;
    private String description;
    private int rating;
    private String category;
}
