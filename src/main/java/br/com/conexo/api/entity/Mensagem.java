package br.com.conexo.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "mensagem")
public class Mensagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String texto;

    @Column(name = "data_hora", nullable = false)
    private Instant dataHora;

    @ManyToOne(optional = false)
    @JoinColumn(name = "remetente_id", nullable = false)
    private Usuario remetente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinatario_id", nullable = false)
    private Usuario destinatario;

    protected Mensagem() {
    }

    public Mensagem(String texto, Instant dataHora, Usuario remetente, Usuario destinatario) {
        this.texto = texto;
        this.dataHora = dataHora;
        this.remetente = remetente;
        this.destinatario = destinatario;
    }

    public Long getId() { return id; }

    public String getTexto() { return texto; }

    public void setTexto(String texto) { this.texto = texto; }

    public Instant getDataHora() { return dataHora; }

    public Usuario getRemetente() { return remetente; }

    public Usuario getDestinatario() { return destinatario; }
}