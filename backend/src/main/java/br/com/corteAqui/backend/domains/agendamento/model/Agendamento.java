package br.com.corteAqui.backend.domains.agendamento.model;

import br.com.corteAqui.backend.domains.cliente.model.Cliente;
import br.com.corteAqui.backend.domains.agendamento.enums.StatusAgendamento;
import br.com.corteAqui.backend.domains.horario.model.Horario;
import br.com.corteAqui.backend.domains.servico.model.Servicos;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_agendamentos", schema = "gerencia")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Agendamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "idHorario", nullable = false)
    private Horario horario;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusAgendamento statusAgendamento;

    @ManyToOne
    @JoinColumn(name = "idServico", nullable = false)
    private Servicos servicos;

    @ManyToOne
    @JoinColumn(name = "idCliente", nullable = false)
    private Cliente cliente;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    private LocalDateTime dataConclusao;

}
