package com.zpwj.fungames.Model;

import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Table
@AllArgsConstructor
public class Publisher {
    int id;
    String name;
}
