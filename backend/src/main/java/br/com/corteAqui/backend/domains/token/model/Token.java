package br.com.corteAqui.backend.domains.token.model;

import br.com.corteAqui.backend.domains.cliente.model.Cliente;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_tokens", schema = "confirmacao")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne
    @JoinColumn(name = "idUsuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    boolean ativo;
}
