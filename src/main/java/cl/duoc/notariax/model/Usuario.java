package cl.duoc.notariax.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    private String rut;
    private String nombreCompleto;
    private String email;
    private String password;

    public Usuario() {
    }

    public Usuario(String rut, String nombreCompleto, String email, String password) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.password = password;
    }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
