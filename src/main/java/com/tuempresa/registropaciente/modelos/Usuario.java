package com.tuempresa.registropaciente.modelos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {
    private int id;
    private String username;
    private String passwordHash; // formato: sal:hash (ambos en hexadecimal)
}