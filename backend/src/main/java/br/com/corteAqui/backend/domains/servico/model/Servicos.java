package br.com.corteAqui.backend.domains.servico.model;

import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import br.com.corteAqui.backend.domains.categoria.model.Categoria;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_servicos", schema = "gerencia")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Servicos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomeServico;

    @Column(nullable = false)
    private double preco;

    @ManyToOne
    @JoinColumn(name = "idCategoria", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "idBarbeiro", nullable = false)
    private Barbeiro barbeiro;
}
