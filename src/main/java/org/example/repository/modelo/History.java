package org.example.repository.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial")
public class History {

    @Id
    @GeneratedValue(generator = "seq_historial", strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "seq_historial", sequenceName = "seq_historial", allocationSize = 1)
    @Column(name = "his_id")
    private Integer id;

    @Column(name = "his_usuario_id", nullable = false)
    private Integer usuarioId;

    //  Debe ser nullable en BD y aquí
    @Column(name = "his_recurso_id", nullable = true)
    private Integer recursoId;

    // ====== EXTERNOS (OPENALEX) ======
    @Column(name = "his_external_source", length = 30)
    private String externalSource; // "OPENALEX"

    @Column(name = "his_external_title", length = 500)
    private String externalTitle;

    @Column(name = "his_external_url", length = 1000)
    private String externalUrl;

    @Column(name = "his_year")
    private Integer year;

    // ====== metadata común ======
    @Column(name = "his_query", length = 255)
    private String query;

    @Column(name = "his_relevancia")
    private Integer relevancia;

    @Column(name = "his_clicked_at", nullable = false)
    private LocalDateTime clickedAt;

    @PrePersist
    public void prePersist() {
        this.clickedAt = LocalDateTime.now();
    }

    // ===== getters & setters =====
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

    public Integer getRecursoId() { return recursoId; }
    public void setRecursoId(Integer recursoId) { this.recursoId = recursoId; }

    public String getExternalSource() { return externalSource; }
    public void setExternalSource(String externalSource) { this.externalSource = externalSource; }

    public String getExternalTitle() { return externalTitle; }
    public void setExternalTitle(String externalTitle) { this.externalTitle = externalTitle; }

    public String getExternalUrl() { return externalUrl; }
    public void setExternalUrl(String externalUrl) { this.externalUrl = externalUrl; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public Integer getRelevancia() { return relevancia; }
    public void setRelevancia(Integer relevancia) { this.relevancia = relevancia; }

    public LocalDateTime getClickedAt() { return clickedAt; }
    public void setClickedAt(LocalDateTime clickedAt) { this.clickedAt = clickedAt; }

    // Alias por compatibilidad
    public LocalDateTime getCreatedAt() { return clickedAt; }
    public void setCreatedAt(LocalDateTime t) { this.clickedAt = t; }
}
