package com.formacion.pedidos.model;

import java.math.BigDecimal;

public class Producto {
	private Long id;
	private String nombre;
	private BigDecimal precio;
	private boolean activado;
	
	public Producto(
            Long id,
            String nombre,
            BigDecimal precio,
            boolean activado) {


        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID no válido");
        }


        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre es obligatorio"
            );
        }


        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.activado = activado;
    }


    public boolean estaActivado() {
        return activado;
    }
    //método de negocio
    public void activar() {
        activado = true;
    }
    //método de negocio
    public void desactivar() {
        activado = false;
    }


    public Long getId() {
        return id;
    }


    public String getNombre() {
        return nombre;
    }


    public BigDecimal getPrecio() {
        return precio;
    }
    
    public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

}
