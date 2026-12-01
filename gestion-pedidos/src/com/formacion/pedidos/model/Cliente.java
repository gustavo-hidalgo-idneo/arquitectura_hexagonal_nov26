package com.formacion.pedidos.model;

public class Cliente {
	private Long id;
	private String nombre;
	private Email email;
	private boolean activado;
	
	public Cliente(
            Long id,
            String nombre,
            Email email,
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
        this.email = email;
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


    public Email getEmail() {
        return email;
    }
    
    public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public void setEmail(Email email) {
		this.email = email;
	}
}
