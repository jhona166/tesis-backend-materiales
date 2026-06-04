package org.example.repository.modelo;


import jakarta.persistence.*;

@Entity
@Table(name="temas")
public class Topic {
    @Id
    @GeneratedValue(generator = "seq_tema",strategy=GenerationType.SEQUENCE)
    @SequenceGenerator(name="seq_tema",sequenceName ="seq_tema", allocationSize = 1)
    @Column(name="tem_id")
    private Integer id;
    @ManyToOne
    @JoinColumn(name="tem_subject_id")
    private  Subject subject;
    @Column(name= "tem_nombre", nullable = false, length = 100)
    private String nombre;
    @Column(name="tem_descripcion", columnDefinition = "TEXT")
    private String descripcion;
    @Column(name="tem_palabras_clave", length = 255)
    private String palabras_clave;
    public Topic(Integer id, String nombre,
                 String descripcion, String palabras_clave) {
        this.id = id;

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.palabras_clave = palabras_clave;
    }

    public Topic() {

    }
    //Setters and Getters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getPalabras_clave() {
        return palabras_clave;
    }

    public void setPalabras_clave(String palabras_clave) {
        this.palabras_clave = palabras_clave;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }
}
