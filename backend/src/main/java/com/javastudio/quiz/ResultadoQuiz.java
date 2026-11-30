package com.javastudio.quiz;

import com.javastudio.usuario.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resultado_quiz")
public class ResultadoQuiz {

    public static final int PONTOS_POR_ACERTO = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String topico;

    @Column(nullable = false)
    private String dificuldade;

    @Column(nullable = false)
    private int acertos;

    @Column(nullable = false)
    private int total;

    @Column(name = "pontos_ganhos", nullable = false)
    private int pontosGanhos;

    @Column(name = "realizado_em", nullable = false)
    private Instant realizadoEm;

    @OneToMany(mappedBy = "resultado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespostaQuiz> respostas = new ArrayList<>();

    protected ResultadoQuiz() {
    }

    public ResultadoQuiz(Usuario usuario, String topico, String dificuldade) {
        this.usuario = usuario;
        this.topico = topico;
        this.dificuldade = dificuldade;
        this.realizadoEm = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    public RespostaQuiz registrar(Pergunta pergunta, String respostaDada) {
        RespostaQuiz resposta = new RespostaQuiz(this, pergunta, respostaDada, pergunta.acertou(respostaDada));
        respostas.add(resposta);
        total = respostas.size();
        acertos = (int) respostas.stream().filter(RespostaQuiz::isCorreta).count();
        pontosGanhos = acertos * PONTOS_POR_ACERTO;
        return resposta;
    }

    public Long getId() {
        return id;
    }

    public String getTopico() {
        return topico;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public int getAcertos() {
        return acertos;
    }

    public int getTotal() {
        return total;
    }

    public int getPontosGanhos() {
        return pontosGanhos;
    }

    public Instant getRealizadoEm() {
        return realizadoEm;
    }

    public List<RespostaQuiz> getRespostas() {
        return respostas;
    }
}
