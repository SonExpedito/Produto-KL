package com.goti.produto.model;
import jakarta.persistence.*;
@Entity
public class ReservaProcessada {
    @Id private String protocolo;
    private boolean aprovado;
    private String motivo;
    public ReservaProcessada() {}
    public ReservaProcessada(String protocolo,boolean aprovado,String motivo){this.protocolo=protocolo;this.aprovado=aprovado;this.motivo=motivo;}
    public boolean isAprovado(){return aprovado;}
    public String getMotivo(){return motivo;}
}
