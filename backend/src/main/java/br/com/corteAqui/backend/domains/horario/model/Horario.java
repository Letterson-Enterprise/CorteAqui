package br.com.corteAqui.backend.domains.horario.model;

import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import br.com.corteAqui.backend.domains.horario.enums.StatusHorario;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "tb_horarios", schema = "gerencia")
@Data
public class Horario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(nullable = false)
    private LocalDate dataHorario;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusHorario statusHorario;

    @ManyToOne
    @JoinColumn(name = "idBarbeiro", nullable = false)
    @JsonIgnore
    private Barbeiro barbeiro;

}
