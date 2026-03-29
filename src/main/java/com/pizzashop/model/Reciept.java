package com.pizzashop.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Hoa_Don")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reciept {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

}
